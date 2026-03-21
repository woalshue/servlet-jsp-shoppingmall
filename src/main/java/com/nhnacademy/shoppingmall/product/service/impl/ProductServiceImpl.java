package com.nhnacademy.shoppingmall.product.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * is_deleted : 0이 정상, 1이면 삭제된 상품
 */
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductCategoryRepository productCategoryRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    @Autowired
    private ProductRepository productRepository;

    // 상품 등록
    @Override
    @Transactional
    public int saveProduct(Product product, List<Integer> categoryIds, List<String> imageUrls) {
        // 상품 기본 정보 저장 및 생성된 상품아이디 반환
        int productId = this.productRepository.save(product);

        // 카테고리 연결 (최대 3개)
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

        if (Objects.isNull(imageUrls)) throw new ProductInvalidException("imageUrl cannot be null");
        // TODO NPE 터질수도 있다고 함
        if (imageUrls.stream().allMatch(url -> Objects.isNull(url) || url.isBlank())) {
            productImageRepository.save(productId, ProductConst.NO_IMAGE);
        }
        return productId;
    }

    @Override
    @Transactional
    public int saveCategory(String name) {
        return categoryRepository.save(name);
    }

    // 상품 수정 (삭제 후 재등록)
    @Override
    @Transactional
    public void updateProduct(Product product, List<Integer> categoryIds, List<String> imageUrls) {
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
        if (Objects.isNull(imageUrls)) throw new ProductInvalidException("imageUrl cannot be null");
        if (imageUrls.stream().allMatch(url -> Objects.isNull(url) || url.isBlank())) {
            productImageRepository.save(product.productId(), ProductConst.NO_IMAGE);
        }
    }

    // 상품 삭제
    @Override
    @Transactional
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
    @Transactional
    public Page<Product> getProducts(int page, int pageSize) {
        return this.productRepository.findAll(page, pageSize);
    }

    // 요구사항 - 검색 시 카테고리는 전체로 간주
    @Override
    @Transactional
    public Page<Product> searchProducts(String name, int page, int pageSize) {
        return this.productRepository.findByProductName(name, page, pageSize);
    }

    // 상품 기본 정보 조회
    @Override
    @Transactional(readOnly = true)
    public Product getProduct(int productId) {
        return this.productRepository.findById(productId).orElse(null);
    }

    @Override
    @Transactional
    public List<Category> getProductCategories(int productId) {
        return this.productCategoryRepository.findCategoriesByProductId(productId);
    }

    // 해당 상품의 이미지 리스트 조회
    @Override
    @Transactional
    public List<ProductImage> getProductImageList(int productId) {
        return this.productImageRepository.findByProductId(productId);
    }

    @Override
    @Transactional
    public int updateProductStock(int productId, int quantity) {
        return productRepository.updateStock(productId, quantity);
    }

    @Override
    @Transactional
    public List<Product> getProductList() {
        return productRepository.findAllProduct();
    }

    @Override
    @Transactional
    public long totalCount() {
        return productRepository.totalCount();
    }

    @Override
    @Transactional
    public List<Category> getCategories() {
        return categoryRepository.getCategories();
    }
// ---
    @Override
    @Transactional
    public int deleteCategory(int categoryId) {
        categoryRepository.findById(categoryId).orElseThrow(
                () -> new CategoryNotFoundException("category not found"));

        return categoryRepository.deleteById(categoryId);
    }

    @Override
    @Transactional
    public List<Product> searchProductsByKeyword(String keyword) {
        if (Objects.isNull(keyword) || keyword.isBlank()) {
            throw new ProductInvalidException("keyword cannot be null OR blank");
        }
        return productRepository.findByProductName(keyword);
    }

    @Override
    @Transactional
    public Page<Product> getProductsByCategory(int categoryId, int page, int pageSize) {
        return this.productRepository.findByCategory(categoryId, page, pageSize);
    }

    // 다시 봐야 함
    @Override
    @Transactional(readOnly = true)
    public Map<Integer, List<Category>> getProductCategoriesMap(List<Product> products) {
        List<Integer> productIds = products.stream()
                .map(Product::productId)
                .toList();

        return this.productCategoryRepository.findCategoriesByProductIds(productIds);
    }

    @Override
    @Transactional
    public Map<Integer, String> getProductNameMap(List<OrderItem> orderItems) {
        Map<Integer, String> productNameMap = new HashMap<>();
        for (OrderItem orderItem : orderItems) {
            Product p = getProduct(orderItem.getProductId());
            if (Objects.nonNull(p)) {
                productNameMap.put(orderItem.getProductId(), p.getProductName());
            }
        }
        return productNameMap;
    }
}
