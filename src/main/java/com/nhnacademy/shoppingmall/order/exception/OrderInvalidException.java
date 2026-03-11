package com.nhnacademy.shoppingmall.order.exception;

public class OrderInvalidException extends RuntimeException {
    public OrderInvalidException(String message) {
        super(message);
    }
}
