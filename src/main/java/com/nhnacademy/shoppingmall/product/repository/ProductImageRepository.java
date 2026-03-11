package com.nhnacademy.shoppingmall.product.repository;

import com.nhnacademy.shoppingmall.product.domain.ProductImage;

import java.util.List;
import java.util.Optional;

public interface ProductImageRepository {

    int save(int productId, String imageUrl);

    Optional<ProductImage> findByImageId(int imageId);

    List<ProductImage> findByProductId(int productId);

    int deleteByProductId(int productId);
}
