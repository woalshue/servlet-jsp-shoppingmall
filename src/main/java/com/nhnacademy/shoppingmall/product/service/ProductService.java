package com.nhnacademy.shoppingmall.product.service;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.domain.ProductImage;

import java.util.List;
import java.util.Map;

public interface ProductService {

    // 상품 등록 (상품정보 + 카테고리 연결 + 상세 이미지)
    int saveProduct(Product product, List<Integer> categoryIds, List<String> imageUrls);

    int saveCategory(String name);

    // 상품 수정 (상품정보 수정 + 기존 카테고리/이미지 삭제 후 재등록)
    void updateProduct(Product product, List<Integer> categoryIds, List<String> imageUrls);

    // 상품 삭제 (카테고리 연결정보/이미지정보 우선 삭제 후 상품 삭제)
    void deleteProduct(int productId);

    // 상품 상세 조회 (상품정보 + 연결된 카테고리 + 이미지리스트)
    Product getProduct(int productId);

    // 목록 조회 (페이징)
    Page<Product> getProducts(int page, int pageSize); // 전체 목록 페이징

    // 검색 시 카테고리는 전체로 간주
    Page<Product> searchProducts(String name, int page, int pageSize);

    // 해당 상품의 카테고리들
    List<Category> getProductCategories(int productId);

    // 해당 상품의 이미지들
    List<ProductImage> getProductImageList(int productId);

    int updateProductStock(int productId, int quantity);

    List<Product> getProductList();

    long totalCount();

    List<Category> getCategories();

    int deleteCategory(int categoryId);

    List<Product> searchProductsByKeyword(String keyword);

    Page<Product> getProductsByCategory(int categoryId, int page, int pageSize);

    Map<Integer, List<Category>> getProductCategoriesMap(List<Product> products);

    Map<Integer, String> getProductNameMap(List<OrderItem> orderItems);
}