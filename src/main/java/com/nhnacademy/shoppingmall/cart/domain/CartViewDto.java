package com.nhnacademy.shoppingmall.cart.domain;

import java.util.List;

public record CartViewDto(
        Integer cartItemId,
        Integer productId,
        String productName,  // JOIN으로 가져온 상품명
        int price,           // JOIN으로 가져온 가격
        int quantity,
        int totalPrice       // (price * quantity) 서비스에서 계산
) {}
