package com.nhnacademy.shoppingmall.order.exception;

public class OrderTableException extends RuntimeException {
    public OrderTableException(String message, Throwable cause) {
        super(message, cause);
    }
    public OrderTableException(String m) {
        super(m);
    }
}
