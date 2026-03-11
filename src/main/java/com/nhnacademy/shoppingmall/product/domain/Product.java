package com.nhnacademy.shoppingmall.product.domain;

import java.time.LocalDateTime;

public record Product(
        int productId,
        String productName,
        String description,
        int price,
        String thumbnail,
        int stock,
        LocalDateTime createdAt,
        String vendor
) {
    // 상품 등록 시 사용할 편의 생성자 (ID는 0, 시간은 현재시간으로 초기화)
    public Product(String productName, String description, int price, String thumbnail, int stock, String vendor) {
        this(0, productName, description, price, thumbnail, stock, LocalDateTime.now(), vendor);
    }
}

