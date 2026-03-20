package com.nhnacademy.shoppingmall.product.repository.impl;

import static org.junit.jupiter.api.Assertions.*;
import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.domain.ProductImage;
import com.nhnacademy.shoppingmall.product.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductImageRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        RootConfig.class
})
@Transactional
public class ProductImageRespositoryImplTest {

    @Autowired
    private ProductImageRepository productImageRepository;

    @Autowired
    private ProductRepository productRepository;

    private int testProductId;

    @BeforeEach
    void setUp() {
        Product product = new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사");
        testProductId = productRepository.save(product);
    }

    @Test
    @DisplayName("saveAndFindByImageId")
    void saveAndFindByImageId() {
        String url = "url";
        int generatedId = productImageRepository.save(testProductId, url); // 이미지 아이디

        Optional<ProductImage> found = productImageRepository.findByImageId(generatedId);

        assertTrue(found.isPresent());
        assertEquals(url, found.get().getImageUrl());
        assertEquals(testProductId, found.get().getProductId());
    }

    @Test
    @DisplayName("findByProductId")
    void findByProductId() {
        productImageRepository.save(testProductId, "url1");
        productImageRepository.save(testProductId, "url2");

        List<ProductImage> images = productImageRepository.findByProductId(testProductId);

        assertEquals(2, images.size());
    }

    @Test
    @DisplayName("deleteByProductId")
    void deleteByProductId() {
        productImageRepository.save(testProductId, "deleteUrl");

        int result = productImageRepository.deleteByProductId(testProductId);

        assertEquals(1, result);
        assertTrue(productImageRepository.findByProductId(testProductId).isEmpty());
    }
}
