package com.nhnacademy.shoppingmall.order.exception;

public class OrderItemTableException extends RuntimeException {
    public OrderItemTableException(String message) {
        super(message);
    }

    public OrderItemTableException(String message, Throwable cause) {
        super(message, cause);
    }
}
