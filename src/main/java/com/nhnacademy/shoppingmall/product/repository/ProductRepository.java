package com.nhnacademy.shoppingmall.product.repository;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    // 여기서 상품 저장 후 생성된 PK(ProductId)를 리턴해줘야 할듯
    int save(Product product);

    Optional<Product> findById(int productId);

    long totalCount();

    // 페이징 조회 (관리자 페이지 이런데에서)
    Page<Product> findAll(int page, int pageSize);

    Page<Product> findByProductName(String name, int page, int pageSize);

    int update(Product product);

    int updateStock(int productId, int stock);

    int delete(int productId);

    int findStockByProductId(int productId);

    List<Product> findAllProduct();

    List<Product> findByProductName(String keyword);

    Page<Product> findByCategory(int categoryId, int page, int pageSize);

    int getStockForUpdate(int productId);
}
