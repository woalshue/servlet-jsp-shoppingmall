package com.nhnacademy.shoppingmall.product.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.domain.ProductConst;
import com.nhnacademy.shoppingmall.product.domain.ProductImage;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryInvalidException;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryNotFoundException;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductException;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.product.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductCategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductImageRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.service.ProductService;

import java.util.List;
import java.util.Objects;

/**
 * is_deleted : 0이 정상, 1이면 삭제된 상품
 */
public class ProductServiceImpl implements ProductService {

    private final CategoryRepository categoryRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductRepository productRepository;

    public ProductServiceImpl(final CategoryRepository categoryRepository,
                              final ProductCategoryRepository productCategoryRepository,
                              final ProductImageRepository productImageRepository,
                              final ProductRepository productRepository
    ) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository);
        this.productCategoryRepository = Objects.requireNonNull(productCategoryRepository);
        this.productImageRepository = Objects.requireNonNull(productImageRepository);
        this.productRepository = Objects.requireNonNull(productRepository);
    }

    // 상품 등록
    @Override
    public int saveProduct(Product product, List<Integer> categoryIds, List<String> imageUrls) {

        if (Objects.isNull(product) || Objects.isNull(categoryIds) || Objects.isNull(imageUrls)) {
            throw new ProductException("product OR categoryIds OR  imageUrls cannot be null");
        }

        // 파라미터로 넘어온 카테고리아이디들 리스트가 비어있다면 (List.of(빈 리스트)는 위의 검증에서 잡힘)
        if (categoryIds.isEmpty()) {
            throw new CategoryInvalidException("최소 1개의 카테고리를 선택해야 합니다!");
        }

        if (categoryIds.size() > 3) {
            throw new CategoryInvalidException("하나의 상품은 최대 3개의 카테고리에 속할 수 있습니다!");
        }

        // 상품 기본 정보 저장 및 생성된 상품아이디 반환
        int productId = this.productRepository.save(product);

        // 카테고리 연결 (최대 3개)
        // todo 여기서 상품 등록할 때 적어도 한 개의 카테고리에 속하게 해야 함 -> 안 속하면 팝업 -> 다시 그 화면 그대로 (선택하도록)
        if (Objects.nonNull(categoryIds)) {
            for (int categoryId : categoryIds) {
                categoryRepository.findById(categoryId)
                        .orElseThrow(
                                () -> new CategoryInvalidException("category not found: %s".formatted(categoryId)));
                this.productCategoryRepository.save(productId, categoryId);
            }
        } else {
            throw new CategoryInvalidException("categoryIds cannot be null");
        }

        // 상세 이미지 저장
        if (Objects.nonNull(imageUrls)) {
            for (String imageUrl : imageUrls) {
                if (Objects.isNull(imageUrl) || imageUrl.isBlank()) {
                    continue;
                }
                this.productImageRepository.save(productId, imageUrl);
            }
        }

        if (imageUrls.stream().allMatch(url -> Objects.isNull(url) || url.isBlank())) {
            productImageRepository.save(productId, ProductConst.NO_IMAGE);
        }
        return productId;
    }

    @Override
    public int saveCategory(String name) {
        if (Objects.isNull(name) || name.isBlank()) {
            throw new CategoryInvalidException("name cannot be null or blank");
        }
        return categoryRepository.save(name);
    }

    // 상품 수정 (삭제 후 재등록)
    @Override
    public void updateProduct(Product product, List<Integer> categoryIds, List<String> imageUrls) {
        if (Objects.isNull(product) || Objects.isNull(categoryIds) || Objects.isNull(imageUrls)) {
            throw new ProductException("product OR categoryIds OR  imageUrls cannot be null");
        }

        // 파라미터로 넘어온 카테고리아이디들 리스트가 비어있다면 (List.of(빈 리스트)는 위의 검증에서 잡힘)
        if (categoryIds.isEmpty()) {
            throw new CategoryInvalidException("최소 1개의 카테고리를 선택해야 합니다!");
        }

        if (categoryIds.size() > 3) {
            throw new CategoryInvalidException("하나의 상품은 최대 3개의 카테고리에 속할 수 있습니다!");
        }

        // 기본 정보 수정
        this.productRepository.update(product);

        // 기존 연결 (카테고리, 이미지) 싹 지우기
        this.productCategoryRepository.deleteByProductId(product.productId());
        this.productImageRepository.deleteByProductId(product.productId());

        if (Objects.nonNull(categoryIds)) {
            for (int categoryId : categoryIds) {
                categoryRepository.findById(categoryId)
                        .orElseThrow(
                                () -> new CategoryInvalidException("category not found: %s".formatted(categoryId)));
                this.productCategoryRepository.save(product.productId(), categoryId);
            }
        } else {
            throw new CategoryInvalidException("categoryIds cannot be null");
        }

        if (Objects.nonNull(imageUrls)) {
            for (String imageUrl : imageUrls) {
                if (Objects.isNull(imageUrl) || imageUrl.isBlank()) {
                    continue;
                }
                this.productImageRepository.save(product.productId(), imageUrl);
            }
        }

        if (imageUrls.stream().allMatch(url -> Objects.isNull(url) || url.isBlank())) {
            productImageRepository.save(product.productId(), ProductConst.NO_IMAGE);
        }
    }

    // 상품 삭제
    @Override
    public void deleteProduct(int productId) {
        // 상품의 상태만 삭제됨 으로 변경
        // 연결된 카테고리나 이미지는 이미지나 데이터 보존 위해 안 지움
        if (productId <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        this.productRepository.delete(productId);
    }

    // 상품 전체 목록 페이징하여 가져옴
    @Override
    public Page<Product> getProducts(int page, int pageSize) {
        if (page <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        if (pageSize <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        return this.productRepository.findAll(page, pageSize);
    }

    // 요구사항 - 검색 시 카테고리는 전체로 간주
    @Override
    public Page<Product> searchProducts(String name, int page, int pageSize) {
        if (Objects.isNull(name) || name.isBlank()) {
            throw new ProductInvalidException("name cannot be null or blank");
        }
        if (page <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        if (pageSize <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        return this.productRepository.findByProductName(name, page, pageSize);
    }

    // 상품 기본 정보 조회
    @Override
    public Product getProduct(int productId) {
        if (productId <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        return this.productRepository.findById(productId).orElse(null); // 없으면 널 (예외처리 해도 될듯)
    }

    @Override
    public List<Category> getProductCategories(int productId) {
        if (productId <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        return this.productCategoryRepository.findCategoriesByProductId(productId);
    }

    // 해당 상품의 이미지 리스트 조회
    @Override
    public List<ProductImage> getProductImageList(int productId) {
        if (productId <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        return this.productImageRepository.findByProductId(productId);
    }

    @Override
    public int updateProductStock(int productId, int quantity) {
        if (productId <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        return productRepository.updateStock(productId, quantity);
    }

    @Override
    public List<Product> getProductList() {
        return productRepository.findAllProduct();
    }

    @Override
    public long totalCount() {
        return productRepository.totalCount();
    }

    @Override
    public List<Category> getCategories() {
        return categoryRepository.getCategories();
    }

    @Override
    public int deleteCategory(int categoryId) {
        if (categoryId <= 0) {
            throw new CategoryInvalidException("categoryId cannot be negative or zero");
        }

        // 파라미터 검증
        categoryRepository.findById(categoryId).orElseThrow(
                () -> new CategoryNotFoundException("category not found"));

        return categoryRepository.deleteById(categoryId);
    }

    @Override
    public List<Product> searchProductsByKeyword(String keyword) {
        if (Objects.isNull(keyword) || keyword.isBlank()) {
            throw new ProductInvalidException("keyword cannot be null OR blank");
        }
        return productRepository.findByProductName(keyword);
    }
}
