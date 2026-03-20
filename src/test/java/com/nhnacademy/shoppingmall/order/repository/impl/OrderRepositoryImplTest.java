package com.nhnacademy.shoppingmall.order.repository.impl;

import static org.junit.jupiter.api.Assertions.*;
import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        RootConfig.class
})
@Transactional
class OrderRepositoryImplTest {

    private User testUser;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        testUser = new User("testUser", "testName", "userPassword", "19990909", User.Auth.ROLE_USER, 1_000_000, LocalDateTime.now(), null, false);
        userRepository.save(testUser);
    }

    @Test
    @DisplayName("save")
    void saveTest() {
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        int orderId = orderRepository.save(testOrder);
        Optional<Order> order = orderRepository.findByOrderId(orderId);
        assertEquals("testUser", order.get().getUserId());
        assertEquals("서울시 강남구", order.get().getDeliveryAddress());
    }

    @Test
    @DisplayName("findByOrderAndUserId")
    void findByOrderAndUserIdTest() {
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        int orderId = orderRepository.save(testOrder);
        Optional<Order> order = orderRepository.findByOrderIdAndUserId(orderId, "testUser");
        assertEquals("서울시 강남구", order.get().getDeliveryAddress());
    }

    @Test
    @DisplayName("findByOrderId")
    void findByOrderIdTest() {
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        int orderId = orderRepository.save(testOrder);
        Optional<Order> order = orderRepository.findByOrderId(orderId);
        assertEquals("testUser", order.get().getUserId());
        assertEquals("서울시 강남구", order.get().getDeliveryAddress());
    }

    @Test
    @DisplayName("findAllByActiveUser")
    void findByActiveUserTest() {
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        orderRepository.save(testOrder);
        Page<Order> orderPage = orderRepository.findAllByActiveUser(1, 1);

        assertNotNull(orderPage);
        assertFalse(orderPage.getContent().isEmpty());
        assertTrue(orderPage.getTotalCount() >= 1L);
    }

    @Test
    @DisplayName("findAllByDeletedUser")
    void findByDeletedUserTest() {
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        orderRepository.save(testOrder);
        userRepository.deleteByUserId("testUser");
        Page<Order> orderPage = orderRepository.findAllByDeletedUser(1, 1);
        assertNotNull(orderPage);
        assertFalse(orderPage.getContent().isEmpty());
        assertTrue(orderPage.getTotalCount() >= 1L);
    }

    @Test
    @DisplayName("totalCount")
    void totalCountByUserIdTest() {
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        orderRepository.save(testOrder);
        long orderCount = orderRepository.totalCountByUserId("testUser");
        assertEquals(1, orderCount);
    }

    @Test
    @DisplayName("findAllByUserId")
    void findAllByUserIdTest() {
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        orderRepository.save(testOrder);
        Page<Order> orderPage = orderRepository.findAllByUserId("testUser", 1, 1);
        assertNotNull(orderPage);
        assertFalse(orderPage.getContent().isEmpty());
        assertTrue(orderPage.getTotalCount() >= 1L);
    }

    @Test
    @DisplayName("totalCount")
    void totalCountTest() {
        long before = orderRepository.totalCount();
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        orderRepository.save(testOrder);
        long after = orderRepository.totalCount();
        assertEquals(before + 1 , after);
    }

    @Test
    @DisplayName("findAllIncludingDeleteUser")
    void findAllIncludingDeleteUserTest() {
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        orderRepository.save(testOrder);
        Page<Order> orderPage = orderRepository.findAllIncludingDeleteUser(1, 1);
        assertNotNull(orderPage);
        assertFalse(orderPage.getContent().isEmpty());
        assertTrue(orderPage.getTotalCount() >= 1L);
    }

    @Test
    @DisplayName("updateStatus")
    void updateStatusTest() {
        Order testOrder = new Order("testUser", 50000, 50000, 5000, LocalDateTime.now(), "서울시 강남구");
        int orderId = orderRepository.save(testOrder);
        orderRepository.updateStatus(orderId, Order.Status.DELIVERED);
        assertEquals(Order.Status.DELIVERED ,orderRepository.findByOrderId(orderId).get().getStatus());
    }
}
