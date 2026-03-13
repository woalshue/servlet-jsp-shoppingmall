package com.nhnacademy.shoppingmall.cart.domain;

import com.nhnacademy.shoppingmall.cart.exception.CartItemInvalidException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Objects;

@ToString
@Getter
@EqualsAndHashCode
public class CartItem {
    private final Integer cartItemId;
    private final int cartId;
    private final int productId;
    private final int quantity;
    private final LocalDateTime createdAt;

    public CartItem(Integer cartId, int productId, int quantity, LocalDateTime createdAt) {
        this(null, cartId, productId, quantity, createdAt);
    }

    public CartItem(Integer cartItemId, int cartId, int productId, int quantity, LocalDateTime createdAt) {
        if (cartId <= 0) {
            throw new CartItemInvalidException("cartId cannot be negative or zero");
        }
        if (productId <= 0) {
            throw new CartItemInvalidException("productId cannot be negative or zero");
        }
        if (quantity <= 0) {
            throw new CartItemInvalidException("quantity cannot be negative or zero");
        }
        if (Objects.isNull(createdAt)) {
            throw new CartItemInvalidException("createdAt cannot be null");
        }
        this.cartItemId = cartItemId;
        this.cartId = cartId;
        this.productId = productId;
        this.quantity = quantity;
        this.createdAt = createdAt;
    }
}
