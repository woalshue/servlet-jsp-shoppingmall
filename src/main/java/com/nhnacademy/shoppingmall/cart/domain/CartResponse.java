package com.nhnacademy.shoppingmall.cart.domain;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

@EqualsAndHashCode
@ToString
@Getter
public class CartResponse {

    private final List<CartViewDto> items;
    private final int grandTotal;

    public CartResponse(List<CartViewDto> items, int grandTotal) {
        this.items = items;
        this.grandTotal = grandTotal;
    }
}