package com.nhnacademy.shoppingmall.product.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductCategoryRepository;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        RootConfig.class
})
@Transactional
public class ProductCategoryRepositoryImplTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductCategoryRepository productCategoryRepository;

    private int testProductId;
    private int testCategoryId;

    @BeforeEach
    void setUp() {
        Product product = new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사");
        testProductId = productRepository.save(product);

        testCategoryId = categoryRepository.save("전자기기");
    }

    @Test
    @DisplayName("saveAndFindCategoriesByProductId")
    void saveAndFindCategoriesByProductId() {
        productCategoryRepository.save(testProductId, testCategoryId);

        List<Category> categories = productCategoryRepository.findCategoriesByProductId(testProductId);

        assertEquals(1, categories.size());
        assertEquals("전자기기", categories.get(0).getName());
    }

    @Test
    @DisplayName("deleteByProductId")
    void deleteByProductId() {
        productCategoryRepository.save(testProductId, testCategoryId);

        int result = productCategoryRepository.deleteByProductId(testProductId);

        assertEquals(1, result);
        List<Category> categories = productCategoryRepository.findCategoriesByProductId(testProductId);
        assertTrue(categories.isEmpty());
    }

    @Test
    @DisplayName("findCategoriesByProductIds")
    void findCategoriesByProductIds() {
        Product product2 = new Product("테스트상품", "설명", 10000, "썸네일", 100, "제조사");
        int testProductId2 = productRepository.save(product2);

        productCategoryRepository.save(testProductId, testCategoryId);
        productCategoryRepository.save(testProductId2, testCategoryId);

        // 리스트 전부 조회
        List<Integer> productIds = List.of(testProductId, testProductId2);
        Map<Integer, List<Category>> result = productCategoryRepository.findCategoriesByProductIds(productIds);

        assertEquals(2, result.size());
        assertTrue(result.containsKey(testProductId));
        assertTrue(result.containsKey(testProductId2));
    }
}
