package com.nhnacademy.shoppingmall.cart.repository.impl;

import com.nhnacademy.shoppingmall.cart.domain.Cart;
import com.nhnacademy.shoppingmall.cart.repository.CartRepository;
import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {RootConfig.class})
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
@Transactional // 각 테스트 후 자동 롤백
public class CartRepositoryImplTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    private Cart cart;
    private int cartId;

    @BeforeEach
    void setUp() {
        User userForTest = new User(
                "testUser10",
                "테스트유저1",
                "password1",
                "19990101",
                User.Auth.ROLE_USER,
                0,
                LocalDateTime.now(),
                null,
                false
        );
        userRepository.save(userForTest);

        cart = new Cart("testUser10", LocalDateTime.now());
        cartId = cartRepository.save(cart);
    }

    @Test
    @DisplayName("save")
    void save() {
        User userForTest2 = new User(
                "testUser11",
                "테스트유저2",
                "password2",
                "19990101",
                User.Auth.ROLE_USER,
                0,
                LocalDateTime.now(),
                null,
                false
        );
        userRepository.save(userForTest2);

        Cart c = new Cart("testUser11", LocalDateTime.now());
        int cId = cartRepository.save(c);
        int findCId = cartRepository.findCartIdByUserId("testUser11");
        assertEquals(cId, findCId);
    }

    @Test
    @DisplayName("findCartIdByUserId")
    void findCartIdByUserId() {
        int resultCartId = cartRepository.findCartIdByUserId("testUser10");
        assertEquals(resultCartId, cartId);
    }

    @Test
    @Order(3)
    @DisplayName("deleteCartByUserId")
    void deleteCartByUserId() {
        int result = cartRepository.deleteCartByUserId("testUser10");
        assertEquals(1, result);
        assertEquals(0, cartRepository.findCartIdByUserId("testUser10"));
    }
}
