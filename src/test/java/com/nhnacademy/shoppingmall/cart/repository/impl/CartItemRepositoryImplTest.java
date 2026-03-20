package com.nhnacademy.shoppingmall.cart.repository.impl;

import com.nhnacademy.shoppingmall.cart.domain.Cart;
import com.nhnacademy.shoppingmall.cart.domain.CartItem;
import com.nhnacademy.shoppingmall.cart.domain.CartViewDto;
import com.nhnacademy.shoppingmall.cart.repository.CartItemRepository;
import com.nhnacademy.shoppingmall.cart.repository.CartRepository;
import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {RootConfig.class})
@Transactional // 각 테스트 후 자동 롤백
public class CartItemRepositoryImplTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    private int testCartId;
    private int testProductId;
    private String testUserId = "testUser100";

    @BeforeEach
    void setUp() {
        User user = new User(testUserId, "테스트", "1234", "20000101", User.Auth.ROLE_USER, 0, LocalDateTime.now(), null, false);
        userRepository.save(user);

        Product product = new Product("테스트상품", "설명", 10000, "썸네일", 100, "제조사");
        testProductId = productRepository.save(product);

        Cart cart = new Cart(testUserId, LocalDateTime.now());
        testCartId = cartRepository.save(cart);
    }

    @Test
    @DisplayName("saveAndFindAllByCartId")
    void saveAndFindAllByCartId() {
        CartItem cartItem = new CartItem(0, testCartId, testProductId, 2, LocalDateTime.now());

        int generatedId = cartItemRepository.save(cartItem);
        List<CartViewDto> items = cartItemRepository.findAllByCartId(testCartId);

        assertTrue(generatedId > 0);
        assertFalse(items.isEmpty());
        assertEquals(testProductId, items.get(0).getProductId());
        assertEquals(20000, items.get(0).getTotalPrice()); // 10000원 * 2개
    }

    @Test
    @DisplayName("findByCartIdAndProductId")
    void findByCartIdAndProductId() {
        CartItem cartItem = new CartItem(0, testCartId, testProductId, 2, LocalDateTime.now());

        cartItemRepository.save(cartItem);

        Optional<CartItem> found = cartItemRepository.findByCartIdAndProductId(testCartId, testProductId);

        assertTrue(found.isPresent());
        assertEquals(testProductId, found.get().getProductId());
    }

    @Test
    @DisplayName("updateQuantity")
    void updateQuantity() {
        CartItem item = new CartItem(0, testCartId, testProductId, 1, LocalDateTime.now());
        int cartItemId = cartItemRepository.save(item);

        int result = cartItemRepository.updateQuantity(testUserId, cartItemId, 10);

        assertEquals(1, result);
        Optional<CartItem> updated = cartItemRepository.findByCartIdAndProductId(testCartId, testProductId);
        assertEquals(10, updated.get().getQuantity());
    }

    @Test
    @DisplayName("delete")
    void deleteAndDeleteAllByCartId() {
        CartItem item = new CartItem(0, testCartId, testProductId, 1, LocalDateTime.now());
        int cartItemId = cartItemRepository.save(item);

        // 하나 삭제
        int deleteResult = cartItemRepository.delete(testUserId, cartItemId);
        assertEquals(1, deleteResult);

        // 전체 비우기
        cartItemRepository.save(item);
        int deleteAllResult = cartItemRepository.deleteAllByCartId(testUserId);

        assertTrue(deleteAllResult >= 1);
        assertTrue(this.cartItemRepository.findAllByCartId(testCartId).isEmpty());
    }
}
