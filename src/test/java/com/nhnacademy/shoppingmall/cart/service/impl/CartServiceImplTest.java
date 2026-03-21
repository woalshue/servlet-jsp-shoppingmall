package com.nhnacademy.shoppingmall.cart.service.impl;

import com.nhnacademy.shoppingmall.cart.domain.Cart;
import com.nhnacademy.shoppingmall.cart.domain.CartItem;
import com.nhnacademy.shoppingmall.cart.domain.CartResponse;
import com.nhnacademy.shoppingmall.cart.domain.CartViewDto;
import com.nhnacademy.shoppingmall.cart.exception.CartInvalidException;
import com.nhnacademy.shoppingmall.cart.exception.CartItemInvalidException;
import com.nhnacademy.shoppingmall.cart.repository.CartItemRepository;
import com.nhnacademy.shoppingmall.cart.repository.CartRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @InjectMocks
    private CartServiceImpl cartService;

    @Test
    @DisplayName("addItem - no cart")
    void addItem_newCart() {
        when(cartRepository.findCartIdByUserId("testUser")).thenReturn(0);
        when(cartRepository.save(any(Cart.class))).thenReturn(1);
        when(cartItemRepository.findByCartIdAndProductId(1, 1)).thenReturn(Optional.empty());
        cartService.addItem("testUser", 1, 1);
        verify(cartRepository, times(1)).save(any(Cart.class));
        verify(cartItemRepository, times(1)).save(any(CartItem.class));
    }

    @Test
    @DisplayName("addItem - already product -> add quantity")
    void addItem_existingItem() {
        CartItem existingItem = mock(CartItem.class);
        when(existingItem.getCartItemId()).thenReturn(1);
        when(existingItem.getQuantity()).thenReturn(3);

        when(cartRepository.findCartIdByUserId("testUser")).thenReturn(1);
        when(cartItemRepository.findByCartIdAndProductId(1, 1)).thenReturn(Optional.of(existingItem));

        cartService.addItem("testUser", 1, 2);
        verify(cartItemRepository, times(1)).updateQuantity("testUser", existingItem.getCartItemId(), 5);
        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    @DisplayName("deleteItem - normal delete")
    void deleteItem_success() {
        cartService.deleteItem("testUser", 1);
        verify(cartItemRepository, times(1)).delete("testUser", 1);
    }

    @Test
    @DisplayName("deleteItem - CartItemInvalidException")
    void deleteItem_invalidCartItemId() {
        assertThrows(CartItemInvalidException.class, () -> cartService.deleteItem("testUser", 0));
        verify(cartItemRepository, never()).delete(anyString(), anyInt());
    }

    @Test
    @DisplayName("getCartItems - no cart")
    void getCartItems_noCart() {
        when(cartRepository.findCartIdByUserId("testUser")).thenReturn(0);
        CartResponse result = cartService.getCartItems("testUser");
        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
        assertEquals(0, result.getGrandTotal());
        verify(cartItemRepository, never()).findAllByCartId(anyInt());
    }

    @Test
    @DisplayName("getCartItems - normal")
    void getCartItems_success() {
        CartViewDto item1 = mock(CartViewDto.class);
        CartViewDto item2 = mock(CartViewDto.class);
        when(item1.getTotalPrice()).thenReturn(25000);
        when(item2.getTotalPrice()).thenReturn(30000);
        when(cartRepository.findCartIdByUserId("testUser")).thenReturn(1);
        when(cartItemRepository.findAllByCartId(1)).thenReturn(List.of(item1, item2));
        CartResponse result = cartService.getCartItems("testUser");
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertEquals(55000, result.getGrandTotal());
        verify(cartItemRepository, times(1)).findAllByCartId(1);
    }

    @Test
    @DisplayName("clearCart_noCart")
    void clearCart_noCart() {
        String userId = "nonExist";

        // 카트아이디 조회했을 때 없음 0 리턴
        when(this.cartRepository.findCartIdByUserId(userId)).thenReturn(0);

        // 예외 안터져야함
        assertDoesNotThrow(() -> {
            this.cartService.clearCart(userId);
        });

        // 카트아이디 조회는 한 번
        verify(this.cartRepository, times(1)).findCartIdByUserId(userId);

        // 카트아이디 0이니까 삭제는 호출안되어야 함
        verify(this.cartItemRepository, never()).deleteAllByCartId(anyString());
    }

    @Test
    @DisplayName("clearCart - normal")
    void clearCart_success() {
        when(cartRepository.findCartIdByUserId("testUser")).thenReturn(1);
        cartService.clearCart("testUser");
        verify(cartItemRepository, times(1)).deleteAllByCartId("testUser");
    }

}