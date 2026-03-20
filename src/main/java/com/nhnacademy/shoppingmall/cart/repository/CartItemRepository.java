package com.nhnacademy.shoppingmall.cart.repository;

import com.nhnacademy.shoppingmall.cart.domain.CartItem;
import com.nhnacademy.shoppingmall.cart.domain.CartViewDto;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository {

    // 장바구니에 상품 추가
    int save(CartItem item);

    // 장바구니 내의 모든 상품 조회
    List<CartViewDto> findAllByCartId(int cartId);

    // 특정 상품이 이미 담겨있는지 확인 (중복체크할떄 쓸듯)
    Optional<CartItem> findByCartIdAndProductId(int cartId, int productId);

    // 특정 상품 수량 변경하기
    int updateQuantity(String userId, int cartItemId, int quantity);

    // 특정 상품 삭제
    int delete(String userId, int cartItemId);

    // 장바구니 비우기
    int deleteAllByCartId(String userId);
}
