package com.nhnacademy.shoppingmall.product.exception.categoryexception;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(String message) {
        super(message);
    }
}
