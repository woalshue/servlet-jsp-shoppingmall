package com.nhnacademy.shoppingmall.product.domain;

import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryInvalidException;

import java.util.Objects;

public record Category(int categoryId, String name) {
    public Category {
        if (Objects.isNull(name) || name.isBlank()) {
            throw new CategoryInvalidException("name cannot be null or blank");
        }
    }

    public int getCategoryId() {
        return this.categoryId;
    }

    public String getName() {
        return this.name;
    }
}