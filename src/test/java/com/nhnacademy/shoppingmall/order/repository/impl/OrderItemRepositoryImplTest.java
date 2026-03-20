package com.nhnacademy.shoppingmall.order.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import static org.junit.jupiter.api.Assertions.*;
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

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        RootConfig.class
})
@Transactional
class OrderItemRepositoryImplTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @BeforeEach
    void setUp() {
        userRepository.save(new User("testUser", "testName", "userPassword", "19990909", User.Auth.ROLE_USER, 1_000_000, LocalDateTime.now(), null, false));
        productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
    }

    @Test
    @DisplayName("save")
    void saveTest() {
        int orderId = orderRepository.save(new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구"));
        int productId = productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        OrderItem orderItem = new OrderItem(productId, orderId, 10, 100000);
        int orderItemId = orderItemRepository.save(orderItem);
        assertTrue(orderItemId > 0);
    }

    @Test
    @DisplayName("findALlByOrderId")
    void findAllByOrderIdTest() {
        int orderId = orderRepository.save(new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구"));
        int productId = productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        OrderItem orderItem = new OrderItem(productId, orderId, 10, 100000);
        orderItemRepository.save(orderItem);
        List<OrderItem> orderItems = orderItemRepository.findAllByOrderId(orderId);
        assertFalse(orderItems.isEmpty());
        assertEquals(1, orderItems.size());
        assertEquals(productId, orderItems.get(0).getProductId());
        assertEquals(orderId, orderItems.get(0).getOrderId());
    }

    @Test
    @DisplayName("findAllOrderItems")
    void findByOrderItemsTest() {
        int orderId = orderRepository.save(new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구"));
        int productId = productRepository.save(new Product("productTemp", "설명", 10000, "썸네일", 100, "제조사"));
        OrderItem orderItem = new OrderItem(productId, orderId, 10, 100000);
        orderItemRepository.save(orderItem);
        Page<OrderItem> orderItemPage = orderItemRepository.findAllOrderItems(1, 1);
        assertNotNull(orderItemPage);
        assertFalse(orderItemPage.getContent().isEmpty());
        assertTrue(orderItemPage.getTotalCount() >= 1L);
    }
}
