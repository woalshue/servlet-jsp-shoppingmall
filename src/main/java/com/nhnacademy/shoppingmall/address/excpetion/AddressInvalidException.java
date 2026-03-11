package com.nhnacademy.shoppingmall.address.excpetion;

public class AddressInvalidException extends IllegalArgumentException {
    public AddressInvalidException(String message) {
        super(message);
    }
}
