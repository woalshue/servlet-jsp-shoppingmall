package com.nhnacademy.shoppingmall.product.repository.impl;

import static org.junit.jupiter.api.Assertions.*;
import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.CategoryRepository;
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
class CategoryRepositoryImplTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    private Product product;
    private Category category;

    @BeforeEach
    void setUp() {
        for (int i = 0; i < 3; i++) {
            productRepository.save(new Product("productTemp" + i, "설명", 10000, "썸네일", 100, "제조사"));
            categoryRepository.save("testCategory" + i);
        }
    }

    @Test
    @DisplayName("save")
    void saveTest() {
        String id = "categoryId";
        int result = categoryRepository.save(id);
        Optional<Category> category1 = categoryRepository.findById(result);
        assertEquals(category1.get().getName(), "categoryId");
    }

    @Test
    @DisplayName("findById")
    void findByIdTest() {
        String name = "categoryId";
        int result =  categoryRepository.save(name);
        Optional<Category> category1 = categoryRepository.findById(result);
        assertTrue(category1.isPresent());
        assertEquals(result, category1.get().getCategoryId());
        assertEquals(name, category1.get().getName());
    }

    @Test
    @DisplayName("findAll")
    void findAllTest() {
        List<Category> initialList = categoryRepository.findAll();
        int initialSize = initialList.size();
        String name = "categoryId";
        String name1 = "categoryId1";

        categoryRepository.save(name);
        categoryRepository.save(name1);

        List<Category> updateList = categoryRepository.findAll();

        assertEquals(initialSize + 2, updateList.size());
    }

    @Test
    @DisplayName("update")
    void updateTest() {
        String originalName = "수정_전_카테고리";
        int generatedId = categoryRepository.save(originalName);
        String updateName = "수정완료카테고리";
        Category updateCategory = new Category(generatedId, updateName);
        int result = categoryRepository.update(updateCategory);
        assertEquals(1, result);
        Optional<Category> found = categoryRepository.findById(generatedId);
        assertTrue(found.isPresent());
        assertEquals(updateName, found.get().getName());
    }

    @Test
    @DisplayName("deleteById")
    void deleteByIdTest() {
        String originalName = "삭제할_카테고리";
        int generatedId = categoryRepository.save(originalName);
        int result = categoryRepository.deleteById(generatedId);
        assertEquals(1, result);
        Optional<Category> found = categoryRepository.findById(generatedId);
        assertTrue(found.isEmpty());
    }

    @Test
    @DisplayName("coundBy")
    void countByIdTest() {
        String originalName = "카테고리";
        int generatedId = categoryRepository.save(originalName);
        int count = categoryRepository.countById(generatedId);
        assertEquals(1, count);
    }

    @Test
    @DisplayName("getCategories")
    void getCategories() {
        List<Category> initialList = categoryRepository.getCategories();
        int initialSize = initialList.size();
        String catName1 = "test1";
        String catName2 = "test2";
        int id1 = categoryRepository.save(catName1);
        int id2 = categoryRepository.save(catName2);
        List<Category> updateList = categoryRepository.getCategories();
        boolean isCat1 = updateList.stream().anyMatch(category1 -> category1.categoryId() == id1 && category1.name().equals(catName1));
        boolean isCat2 = updateList.stream().anyMatch(category1 -> category1.categoryId() == id2 && category1.name().equals(catName2));
        assertTrue(isCat1);
        assertTrue(isCat2);
    }

}
