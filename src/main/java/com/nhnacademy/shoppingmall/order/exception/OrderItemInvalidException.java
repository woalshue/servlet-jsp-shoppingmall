package com.nhnacademy.shoppingmall.order.exception;

public class OrderItemInvalidException extends RuntimeException {
    public OrderItemInvalidException(String message) {
        super(message);
    }
}
