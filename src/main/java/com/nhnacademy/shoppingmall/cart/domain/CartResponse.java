package com.nhnacademy.shoppingmall.cart.domain;

import java.util.List;

public record CartResponse(
        List<CartViewDto> items,
        int grandTotal
) {
    public List<CartViewDto> getItems() {
        return items;
    }
    public int getGrandTotal() {
        return grandTotal;
     }
}