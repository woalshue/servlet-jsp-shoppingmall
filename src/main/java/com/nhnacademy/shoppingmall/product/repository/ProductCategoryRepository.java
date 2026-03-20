package com.nhnacademy.shoppingmall.product.repository;

import com.nhnacademy.shoppingmall.product.domain.Category;

import java.util.List;
import java.util.Map;

public interface ProductCategoryRepository {

    // 상품 하나에 카테고리 하나 연결 (서비스에서 최대 3번 호출)
    int save(int productId, int categoryId);

    // 상품 수정 시 기존 연결 다 끊기 위해
    int deleteByProductId(int productId);

    // 특정 상품에 연결된 모든 카테고리 정보 조회 (조인 쿼리 써야 할 듯)
    List<Category> findCategoriesByProductId(int productId);

    Map<Integer, List<Category>> findCategoriesByProductIds(List<Integer> productIds);
}
