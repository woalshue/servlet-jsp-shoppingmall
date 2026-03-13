package com.nhnacademy.shoppingmall.cart.domain;

import com.nhnacademy.shoppingmall.cart.exception.CartInvalidException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@ToString
@EqualsAndHashCode
public class Cart {
    private final Integer cartId;
    private final String userId;
    private final LocalDateTime createdAt;

    public Cart(String userId, LocalDateTime createdAt) {
        this(null, userId, createdAt);
    }

    public Cart(Integer cartId, String userId, LocalDateTime createdAt) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new CartInvalidException("userId cannot be null or blank");
        }
        if (Objects.isNull(createdAt)) {
            throw new CartInvalidException("cratedAt cannot be null");
        }
        this.cartId = cartId;
        this.userId = userId;
        this.createdAt = createdAt;
    }
}
