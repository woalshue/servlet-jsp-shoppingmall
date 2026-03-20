package com.nhnacademy.shoppingmall.product.repository.impl;

import static org.junit.jupiter.api.Assertions.*;
import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.common.page.Page;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        RootConfig.class
})
@Transactional
public class ProductRepositoryImplTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductCategoryRepository productCategoryRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    @DisplayName("save")
    void saveTest() {
        int result = productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        assertTrue(result > 0);
    }

    @Test
    @DisplayName("findById")
    void findByIdTest() {
        int result = productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        Optional<Product> found = productRepository.findById(result);
        assertEquals(found.get().getProductName(), "productTemp");
    }

    @Test
    @DisplayName("totalCount")
    void totalCountTest() {
        long before = productRepository.totalCount();
        productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        long after = productRepository.totalCount();
        assertEquals(before + 1l, after);
    }

    @Test
    @DisplayName("findByProductName")
    void findByProductNameTest() {
        productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        Page<Product> resultPage = productRepository.findByProductName("productTemp", 1, 2);
        List<Product> products = resultPage.getContent();
        boolean isKeyMatch = products.stream().allMatch(p -> p.productName().contains("productTemp"));
        assertTrue(isKeyMatch);
    }

    @Test
    @DisplayName("findAll")
    void findAllTest() {
        productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        Page<Product> resultPage = productRepository.findByProductName("productTemp", 1, 2);
        List<Product> products = resultPage.getContent();
        boolean isKeyMatch = products.stream().allMatch(p -> p.productName().contains("productTemp"));
        assertTrue(isKeyMatch);
    }

    @Test
    @DisplayName("update")
    void updateTest() {
        int id = productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        LocalDateTime dateTime = productRepository.findById(id).get().createdAt();
        int result = productRepository.update(new Product(id,"productTemp1", "설명", 10000, "썸네일",  100, dateTime, "제조사"));
        assertEquals(1 , result);
    }

    @Test
    @DisplayName("updateStock")
    void updateStockTest() {
        int id = productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        productRepository.updateStock(id, 100);
        Optional<Product> product = productRepository.findById(id);
        assertEquals(product.get().stock(), 200);
    }

    @Test
    @DisplayName("delete")
    void deleteTest() {
        int id = productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        int result = productRepository.delete(id);
        assertEquals(1, result);
        Optional<Product> product = productRepository.findById(id);
        assertTrue(product.isEmpty());
    }

    @Test
    @DisplayName("findStockByProductId")
    void findStockByProductIdTest() {
        int id = productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        int result = productRepository.findStockByProductId(id);
        assertEquals(100, result);
    }

    @Test
    @DisplayName("findAllProduct")
    void findAllProductTest() {
        List<Product> productFirst = productRepository.findAllProduct();
        int beforeSize = productFirst.size();
        productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        List<Product> productSecond = productRepository.findAllProduct();
        int afterSize = productSecond.size();
        assertEquals(beforeSize + 1, afterSize);
    }

    @Test
    @DisplayName("findByProductName")
    void findByProductNameKeywordTest() {
        productRepository.save(new Product("uniqueTestXyz123", "설명", 10000, "썸네일", 100, "제조사"));
        List<Product> products = productRepository.findByProductName("uniqueTestXyz123");
        assertFalse(products.isEmpty());
        assertEquals("uniqueTestXyz123", products.get(0).productName());
    }

    @Test
    @DisplayName("findByCategory")
    void findByCategoryTest() {
        int categoryId = categoryRepository.save("testCategory");
        int productId = productRepository.save(new Product("categoryTestProduct", "설명", 10000, "썸네일", 100, "제조사"));
        productCategoryRepository.save(productId, categoryId);
        Page<Product> productPage = productRepository.findByCategory(categoryId, 1, 10);
        assertFalse(productPage.getContent().isEmpty());
    }

    @Test
    @DisplayName("getStockForUpdate")
    void getStockForUpdateTest() {
        int productId = productRepository.save(new Product("categoryTestProduct", "설명", 10000, "썸네일", 100, "제조사"));
        int stock = productRepository.getStockForUpdate(productId);
        assertEquals(100, stock);
    }
}
