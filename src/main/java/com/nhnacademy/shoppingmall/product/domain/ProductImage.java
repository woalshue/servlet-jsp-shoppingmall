package com.nhnacademy.shoppingmall.product.domain;

import com.nhnacademy.shoppingmall.product.exception.imageexception.ProductImageInvalidException;

import java.util.Objects;

public record ProductImage(int imageId, int productId, String imageUrl) {
    public ProductImage {
        if (Objects.isNull(imageUrl) || imageUrl.isBlank()) {
            throw new ProductImageInvalidException("imageUrl cannot be null or blank");
        }
    }

    public int getImageId() {
        return imageId;
    }

    public int getProductId() {
        return productId;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}