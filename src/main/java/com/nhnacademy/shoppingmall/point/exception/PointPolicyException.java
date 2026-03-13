package com.nhnacademy.shoppingmall.point.exception;

public class PointPolicyException extends RuntimeException {

    public PointPolicyException(String message) {
        super(message);
    }

    public PointPolicyException(String message, Throwable cause) {
        super(message, cause);
    }
}
