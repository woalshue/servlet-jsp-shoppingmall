package com.nhnacademy.shoppingmall.product.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.domain.ProductConst;
import com.nhnacademy.shoppingmall.product.domain.ProductImage;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryInvalidException;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryNotFoundException;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.product.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductCategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductImageRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    private Product mockProduct;
    private List<Integer> categoryIds;
    private List<String> imageUrls;

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private ProductCategoryRepository productCategoryRepository;
    @Mock
    private ProductImageRepository productImageRepository;
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        mockProduct = new Product(1,"testName", "testDescription", 1000, "thumbnail", 100, LocalDateTime.now(), "testVendor");
        categoryIds = List.of(1, 2);
        imageUrls = List.of("image1.jpg", "image2.jpg");
    }

    @Test
    @DisplayName("saveProduct - normal save")
    void saveProduct_success() {
        when(productRepository.save(mockProduct)).thenReturn(1);
        when(categoryRepository.findById(1)).thenReturn(Optional.of(new Category(1, "testCategory100")));
        when(categoryRepository.findById(2)).thenReturn(Optional.of(new Category(2, "testCategory101")));
        int productId = productService.saveProduct(mockProduct, categoryIds, imageUrls);
        assertEquals(1, productId);
        verify(productRepository, times(1)).save(mockProduct);
        verify(productCategoryRepository, times(1)).save(1, 1);
        verify(productCategoryRepository, times(1)).save(1, 2);
        verify(productImageRepository, times(1)).save(1, "image1.jpg");
        verify(productImageRepository, times(1)).save(1, "image2.jpg");
    }

    @Test
    @DisplayName("saveProduct - categoryIds is null CategoryInvalidException")
    void saveProduct_nullCategoryIds() {
        when(productRepository.save(mockProduct)).thenReturn(1);
        when(categoryRepository.findById(999)).thenReturn(Optional.empty());
        assertThrows(CategoryInvalidException.class,
                () -> productService.saveProduct(mockProduct, List.of(999), List.of("image1.jpg")));
        verify(productCategoryRepository, never()).save(anyInt(), anyInt());
    }

    @Test
    @DisplayName("saveProduct - imageUrls null ProductInvalidException")
    void saveProduct_nullImageUrls() {
        when(productRepository.save(mockProduct)).thenReturn(1);
        when(categoryRepository.findById(100)).thenReturn(Optional.of(new Category(1, "testCategory100")));
        assertThrows(ProductInvalidException.class,
                () -> productService.saveProduct(mockProduct, List.of(100), null));
    }

    @Test
    @DisplayName("saveProduct - imageUrls no_image")
    void save_Product_allBlankImageUrls() {
        List<String> blankUrls = List.of("", " ");
        when(productRepository.save(mockProduct)).thenReturn(1);
        when(categoryRepository.findById(1)).thenReturn(Optional.of(new Category(1, "testCategory100")));
        productService.saveProduct(mockProduct, List.of(1), blankUrls);
        verify(productImageRepository, times(1)).save(1, ProductConst.NO_IMAGE);
        verify(productImageRepository, never()).save(1, "");
        verify(productImageRepository, never()).save(1, " ");
    }

    @Test
    @DisplayName("saveCategory - normal save")
    void saveCategory_success() {
        when(categoryRepository.save("testCategory")).thenReturn(1);
        int categoryId = productService.saveCategory("testCategory");
        assertEquals(1, categoryId);
        verify(categoryRepository, times(1)).save("testCategory");
    }

    @Test
    @DisplayName("updateProduct - normal update")
    void updateProduct_success() {
        when(categoryRepository.findById(1)).thenReturn(Optional.of(new Category(1, "testCategory")));
        productService.updateProduct(mockProduct, List.of(1), List.of("image1.jpg"));
        verify(productRepository, times(1)).update(mockProduct);
        verify(productCategoryRepository, times(1)).deleteByProductId(1);
        verify(productImageRepository, times(1)).deleteByProductId(1);
        verify(productCategoryRepository, times(1)).save(1, 1);
        verify(productImageRepository, times(1)).save(1, "image1.jpg");
    }

    @Test
    @DisplayName("updateProduct - categoryId null CategoryInvalidException")
    void updateProduct_nullCategoryIds() {
        assertThrows(CategoryInvalidException.class,
                () -> productService.updateProduct(mockProduct, null, List.of("image1.jpg")));
        verify(productRepository, times(1)).update(mockProduct);
        verify(productCategoryRepository, times(1)).deleteByProductId(1);
        verify(productCategoryRepository, never()).save(anyInt(), anyInt());
    }

    @Test
    @DisplayName("updateProduct - unexist category")
    void update_categoryNotFound() {
        when(categoryRepository.findById(999)).thenReturn(Optional.empty());
        assertThrows(CategoryInvalidException.class,
                () -> productService.updateProduct(mockProduct, List.of(999), List.of("image1.jpg")));
        verify(productCategoryRepository, never()).save(anyInt(), anyInt());
    }

    @Test
    @DisplayName("updateProduct - imageUrls null")
    void updateProduct_nullImageUrls() {
        when(categoryRepository.findById(1)).thenReturn(Optional.of(new Category(1, "testCategory")));
        assertThrows(ProductInvalidException.class,
                () -> productService.updateProduct(mockProduct, List.of(1), null));
        verify(productImageRepository, never()).save(anyInt(), anyString());
    }

    @Test
    @DisplayName("updateProduct - imageUrls blank no_image")
    void updateProduct_allBlankImageUrls() {
        when(categoryRepository.findById(1)).thenReturn(Optional.of(new Category(1, "testCategory")));
        productService.updateProduct(mockProduct, List.of(1), List.of("", " "));
        verify(productImageRepository, times(1)).save(1, ProductConst.NO_IMAGE);
        verify(productImageRepository, never()).save(1, "");
        verify(productImageRepository, never()).save(1, " ");
    }

    @Test
    @DisplayName("deleteProduct - normal delete")
    void deleteProduct_success() {
        productService.deleteProduct(1);
        verify(productRepository, times(1)).delete(1);
    }

    @Test
    @DisplayName("deleteProduct - ProductInvalidException")
    void deleteProduct_invalidProductId() {
        assertThrows(ProductInvalidException.class,
                () -> productService.deleteProduct(0));
        verify(productRepository, never()).delete(anyInt());
    }

    @Test
    @DisplayName("deleteProduct")
    void deleteProduct_negativeProductId() {
        assertThrows(ProductInvalidException.class,
                () -> productService.deleteProduct(-1));
        verify(productRepository, never()).delete(anyInt());
    }

    @Test
    @DisplayName("getProducts - All product paging")
    void getProductsTest() {
        Page<Product> mockPage = new Page<>(List.of(), 10L, 1, 10);
        when(productRepository.findAll(1, 10)).thenReturn(mockPage);
        Page<Product> result = productService.getProducts(1, 10);
        assertNotNull(result);
        verify(productRepository, times(1)).findAll(1, 10);
    }

    @Test
    @DisplayName("searchProducts - search product name")
    void searchProductTest() {
        Page<Product> mockPage = new Page<>(List.of(), 5L, 1, 10);
        when(productRepository.findByProductName("testName", 1, 10)).thenReturn(mockPage);
        Page<Product> result = productService.searchProducts("testName", 1, 10);
        assertNotNull(result);
        verify(productRepository, times(1)).findByProductName("testName", 1, 10);
    }

    @Test
    @DisplayName("getProduct - normal find")
    void getProductTest() {
        when(productRepository.findById(1)).thenReturn(Optional.of(mockProduct));
        Product result = productService.getProduct(1);
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("getProduct - notFound")
    void getProduct_notFound() {
        when(productRepository.findById(999)).thenReturn(Optional.empty());
        Product result = productService.getProduct(999);
        assertNull(result);
        verify(productRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("getProductCategories")
    void getProductCategoriesTest() {
        List<Category> mockCategories = List.of(new Category(1, "testCategory"), new Category(2, "testCategory2"));
        when(productCategoryRepository.findCategoriesByProductId(1)).thenReturn(mockCategories);
        List<Category> result = productService.getProductCategories(1);
        assertNotNull(result);
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(productCategoryRepository, times(1)).findCategoriesByProductId(1);
    }

    @Test
    @DisplayName("getProductImageList")
    void getProductImageListTest() {
        List<ProductImage> mockImage = List.of(new ProductImage(1, 1, "iamge1.jpg"), new ProductImage(2, 1, "image2.jpg"));
        when(productImageRepository.findByProductId(1)).thenReturn(mockImage);
        List<ProductImage> result = productService.getProductImageList(1);
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(productImageRepository, times(1)).findByProductId(1);
    }

    @Test
    @DisplayName("updateProductStock")
    void updateProductStockTest() {
        when(productRepository.updateStock(1, 50)).thenReturn(1);
        int result = productService.updateProductStock(1, 50);
        assertEquals(1, result);
        verify(productRepository, times(1)).updateStock(1, 50);
    }

    @Test
    @DisplayName("getProductList")
    void getProductListTest() {
        List<Product> mockProducts = List.of(mockProduct);
        when(productRepository.findAllProduct()).thenReturn(mockProducts);
        List<Product> result = productService.getProductList();
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1)).findAllProduct();
    }

    @Test
    @DisplayName("totalCount")
    void totalCountTest() {
        when(productRepository.totalCount()).thenReturn(10L);
        long result = productService.totalCount();
        assertEquals(10L, result);
        verify(productRepository, times(1)).totalCount();
    }

    @Test
    @DisplayName("getCategories")
    void getCategoriesTest() {
        List<Category> mockCategories = List.of(new Category(1, "testCategory1"), new Category(2, "testCategory2"));
        when(categoryRepository.getCategories()).thenReturn(mockCategories);
        List<Category> result = productService.getCategories();
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(categoryRepository, times(1)).getCategories();
    }

    @Test
    @DisplayName("deleteCategory - normal delete")
    void deleteCategory_success() {
        when(categoryRepository.findById(1)).thenReturn(Optional.of(new Category(1, "testCategory")));
        when(categoryRepository.deleteById(1)).thenReturn(1);
        int result = productService.deleteCategory(1);
        assertEquals(1, result);
        verify(categoryRepository, times(1)).deleteById(1);
    }

    @Test
    @DisplayName("deleteCategory - CategoryNotFoundException")
    void deleteCategory_notFound() {
        when(categoryRepository.findById(999)).thenReturn(Optional.empty());
        assertThrows(CategoryNotFoundException.class,
        () -> productService.deleteCategory(999));
        verify(categoryRepository, never()).deleteById(anyInt());
    }

    @Test
    @DisplayName("searchProductByKeyword - normal search")
    void searchProductsByKeyword_success() {
        List<Product> mockProducts = List.of(mockProduct);
        when(productRepository.findByProductName("testName")).thenReturn(mockProducts);
        List<Product> result = productService.searchProductsByKeyword("testName");
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1)).findByProductName("testName");
    }

    @Test
    @DisplayName("searchProductsByKeyword - keyword null")
    void searchProductsByKeyword_nullKeyword() {
        assertThrows(ProductInvalidException.class, () -> productService.searchProductsByKeyword(null));
        verify(productRepository, never()).findByProductName(anyString());
    }

    @Test
    @DisplayName("searchProductsByKeyword - keyword blank ProductInvalidException")
    void searchProductsByKeyword_blankKeyword() {
        assertThrows(ProductInvalidException.class, () -> productService.searchProductsByKeyword("  "));
        verify(productRepository, never()).findByProductName(anyString());
    }

    @Test
    @DisplayName("getProductsByCategory")
    void getProductsByCategoryTest() {
        Page<Product> mockPage = new Page<>(List.of(mockProduct), 1L, 1, 10);
        when(productRepository.findByCategory(1, 1, 10)).thenReturn(mockPage);
        Page<Product> result = productService.getProductsByCategory(1, 1, 10);
        assertNotNull(result);
        verify(productRepository, times(1)).findByCategory(1, 1, 10);
    }

    @Test
    @DisplayName("getProductCategoriesMap - map")
    void getProductCategoriesMapTest() {
        List<Product> products = List.of(mockProduct);
        Map<Integer, List<Category>> mockMap = Map.of(1, List.of(new Category(1, "testCategory")));
        when(productCategoryRepository.findCategoriesByProductIds(List.of(1))).thenReturn(mockMap);
        Map<Integer, List<Category>> result = productService.getProductCategoriesMap(products);
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productCategoryRepository, times(1)).findCategoriesByProductIds(List.of(1));
    }

    @Test
    @DisplayName("getProductNameMap")
    void getProductNameMapTest() {
        OrderItem orderItem = new OrderItem(1, 1, 1, 1000);
        when(productRepository.findById(1)).thenReturn(Optional.of(mockProduct));
        Map<Integer, String> result = productService.getProductNameMap(List.of(orderItem));
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("testName", result.get(1));
        verify(productRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("getProductNameMap")
    void getProductNameMap_productNotFound() {
        OrderItem orderItem = new OrderItem( 999, 1, 1, 1000);
        when(productRepository.findById(999)).thenReturn(Optional.empty());
        Map<Integer, String> result = productService.getProductNameMap(List.of(orderItem));
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
