package com.nhnacademy.shoppingmall.cart.exception;

public class CartInvalidException extends RuntimeException {
    public CartInvalidException(String message) {
        super(message);
    }
}
