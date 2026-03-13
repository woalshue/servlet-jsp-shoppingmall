package com.nhnacademy.shoppingmall.cart.domain;

import java.util.List;

public record CartResponse(
        List<CartViewDto> items,
        int grandTotal
) {
}