package com.nhnacademy.shoppingmall.dto;

import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;

public record DtoSet() {

    public record ProductSaveSet(Product product, List<Integer> categoryIds, List<String> imageUrls) {}

}

