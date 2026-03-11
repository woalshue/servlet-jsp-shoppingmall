package com.nhnacademy.shoppingmall.address.excpetion;

public class AddressTableException extends RuntimeException {
    public AddressTableException(String message, Throwable cause) {
        super(message, cause);
    }
    public AddressTableException(String message) {
        super(message);
    }
}
