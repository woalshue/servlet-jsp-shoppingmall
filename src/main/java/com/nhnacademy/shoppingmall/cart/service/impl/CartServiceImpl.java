package com.nhnacademy.shoppingmall.cart.service.impl;

import com.nhnacademy.shoppingmall.cart.domain.Cart;
import com.nhnacademy.shoppingmall.cart.domain.CartItem;
import com.nhnacademy.shoppingmall.cart.domain.CartResponse;
import com.nhnacademy.shoppingmall.cart.domain.CartViewDto;
import com.nhnacademy.shoppingmall.cart.exception.CartItemInvalidException;
import com.nhnacademy.shoppingmall.cart.repository.CartItemRepository;
import com.nhnacademy.shoppingmall.cart.repository.CartRepository;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public CartServiceImpl(final CartRepository cartRepository, final CartItemRepository cartItemRepository) {
        this.cartRepository = Objects.requireNonNull(cartRepository);
        this.cartItemRepository = Objects.requireNonNull(cartItemRepository);
    }


    @Override
    public void addItem(String userId, int productId, int quantity) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new CartItemInvalidException("userId cannot be null or blank");
        }
        if (productId <= 0) {
            throw new CartItemInvalidException("productId cannot be negative or zero");
        }
        if (quantity <= 0) {
            throw new CartItemInvalidException("quantity cannot be negative or zero");
        }

        // 유저의 장바구니 아이디 조회
        int cartId = this.cartRepository.findCartIdByUserId(userId);

        // 장바구니가 없으면 새로 생성 (레포에서 0 리턴 시)
        if (cartId == 0) { // Cart가 없을 때 = 0
            cartId = this.cartRepository.save(new Cart(userId, LocalDateTime.now()));
        }

        // 해당 상품이 이미 장바구니에 있는지 확인
        Optional<CartItem> existingItem = this.cartItemRepository.findByCartIdAndProductId(cartId, productId);

        // 이미 있으면
        if (existingItem.isPresent()) {
            // 수량 기존에서 합산 후 업데이트
            int newQuantity = existingItem.get().getQuantity() + quantity;
            this.cartItemRepository.updateQuantity(existingItem.get().getCartItemId(), newQuantity);
        } else { // 없으면
            CartItem cartItem = new CartItem(cartId, productId, quantity, LocalDateTime.now());
            cartItemRepository.save(cartItem);
        }
    }

    @Override
    public void updateItemQuantity(int cartItemId, int quantity) {
        if (cartItemId <= 0) {
            throw new CartItemInvalidException("cartItemId cannot be negative or zero");
        }

        cartItemRepository.updateQuantity(cartItemId, quantity);
    }


    @Override
    public void deleteItem(int cartItemId) {
        if (cartItemId <= 0) {
            throw new CartItemInvalidException("cartItemId cannot be negative or zero");
        }

        cartItemRepository.delete(cartItemId);
    }

    @Override
    public CartResponse getCartItems(String userId) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new CartItemInvalidException("userId cannot be null or blank");
        }

        int cartId = this.cartRepository.findCartIdByUserId(userId);

        if (cartId == 0) {
            return new CartResponse(Collections.emptyList(), 0);
        }

        // 카트아이템레포지토리에서 상품목록 가져오기 (조인 쿼리 결과)
        List<CartViewDto> items = this.cartItemRepository.findAllByCartId(cartId);

        // 전체 합계 계산
        int grantTotal = items.stream()
                .mapToInt(CartViewDto::totalPrice)
                .sum();

        return new CartResponse(items, grantTotal);
    }

    // 해당 유저 카트 밀어버릴려고
    @Override
    public void clearCart(String userId) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new CartItemInvalidException("userId cannot be null or blank");
        }

        int cartId = this.cartRepository.findCartIdByUserId(userId);
        if (cartId <= 0) { // 비울 게 없는 상황이야 -> 아무 짓도 안 하고 그냥 메서드가종료되면 되는거지
            log.debug("Nothing to clear this cart: userId: {}, cartId: {}", userId, cartId);
            return;
        }

        // 카트가 있을 때만 삭제 로직 수행
        this.cartItemRepository.deleteAllByCartId(cartId);
    }
}
