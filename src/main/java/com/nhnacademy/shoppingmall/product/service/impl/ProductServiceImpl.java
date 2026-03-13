package com.nhnacademy.shoppingmall.product.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.common.mvc.annotation.Inject;
import com.nhnacademy.shoppingmall.common.mvc.annotation.Service;
import com.nhnacademy.shoppingmall.dto.DtoSet;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.domain.ProductConst;
import com.nhnacademy.shoppingmall.product.domain.ProductImage;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryInvalidException;
import com.nhnacademy.shoppingmall.product.exception.imageexception.ProductImageInvalidException;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductException;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.product.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductCategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductImageRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.service.ProductService;

import java.util.List;
import java.util.Objects;

import static com.nhnacademy.shoppingmall.product.domain.ProductConst.NO_IMAGE;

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
    public int saveProduct(DtoSet.ProductSaveSet productSaveSet) {

        if (Objects.isNull(productSaveSet)) {
            throw new ProductException("productSet cannot be null");
        }

        // 상품 기본 정보 저장 및 생성된 상품아이디 반환
        int productId = this.productRepository.save(productSaveSet.product());

        // 카테고리 연결 (최대 3개)
        if (Objects.nonNull(productSaveSet.categoryIds())) {
            for (int categoryId : productSaveSet.categoryIds()) {
                categoryRepository.findById(categoryId)
                        .orElseThrow(
                                () -> new CategoryInvalidException("category not found: %s".formatted(categoryId)));
                this.productCategoryRepository.save(productId, categoryId);
            }
        } else {
            throw new CategoryInvalidException("categoryIds cannot be null");
        }

        // 상세 이미지 저장
        if (Objects.nonNull(productSaveSet.imageUrls())) {
            for (String imageUrl : productSaveSet.imageUrls()) {
                if (Objects.isNull(imageUrl) || imageUrl.isBlank()) {
                    throw new ProductImageInvalidException("imageUrl cannot be null or blank");
                }
                this.productImageRepository.save(productId, imageUrl);
            }
        } else {
            productImageRepository.save(productId, ProductConst.NO_IMAGE);
        }

        return productId;
    }

    // 상품 수정 (삭제 후 재등록)
    @Override
    public void updateProduct(DtoSet.ProductSaveSet productSaveSet) {
        if (Objects.isNull(productSaveSet)) {
            throw new ProductException("product cannot be null");
        }
        // 기본 정보 수정
        this.productRepository.update(productSaveSet.product());

        // 기존 연결 (카테고리, 이미지) 싹 지우기
        this.productCategoryRepository.deleteByProductId(productSaveSet.product().productId());
        this.productImageRepository.deleteByProductId(productSaveSet.product().productId());

        if (Objects.nonNull(productSaveSet.categoryIds())) {
            for (int categoryId : productSaveSet.categoryIds()) {
                categoryRepository.findById(categoryId)
                        .orElseThrow(
                                () -> new CategoryInvalidException("category not found: %s".formatted(categoryId)));
                this.productCategoryRepository.save(productSaveSet.product().productId(), categoryId);
            }
        } else {
            throw new CategoryInvalidException("categoryIds cannot be null");
        }

        if (Objects.nonNull(productSaveSet.imageUrls())) {
            for (String imageUrl : productSaveSet.imageUrls()) {
                if (Objects.isNull(imageUrl) || imageUrl.isBlank()) {
                    throw new ProductImageInvalidException("imageUrl cannot be null or blank");
                }
                this.productImageRepository.save(productSaveSet.product().productId(), imageUrl);
            }
        } else {
            productImageRepository.save(productSaveSet.product().productId(), ProductConst.NO_IMAGE);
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
}
