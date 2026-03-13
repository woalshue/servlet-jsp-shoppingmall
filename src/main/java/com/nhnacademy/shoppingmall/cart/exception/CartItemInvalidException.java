package com.nhnacademy.shoppingmall.cart.exception;

public class CartItemInvalidException extends RuntimeException {
    public CartItemInvalidException(String message) {
        super(message);
    }
}
