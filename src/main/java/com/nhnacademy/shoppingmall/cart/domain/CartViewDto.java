package com.nhnacademy.shoppingmall.cart.domain;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@EqualsAndHashCode
@ToString
@Getter
public class CartViewDto {

    private final Integer cartItemId;
    private final Integer productId;
    private final String productName; // JOIN으로 가져온 상품명
    private final int price;         // JOIN으로 가져온 가격
    private final int quantity;
    private final int totalPrice;       // (price * quantity) 서비스에서 계산

    public CartViewDto(Integer cartItemId, Integer productId, String productName, int price, int quantity, int totalPrice) {
        this.cartItemId = cartItemId;
        this.productId = productId;
        this.price = price;
        this.productName = productName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
    }
}
