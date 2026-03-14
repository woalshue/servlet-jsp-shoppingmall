package com.nhnacademy.shoppingmall.product.dto;

import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;

    public record ProductResponse(Product product, List<Integer> categoryIds, List<String> imageUrls) {

        public Product getProduct() {
            return product;
        }

        public List<Integer> getCategoryIds() {
            return categoryIds;
        }

        public List<String> getImageUrls() {
            return imageUrls;
        }
    }


