package com.nhnacademy.shoppingmall.cart.service;

import com.nhnacademy.shoppingmall.cart.domain.CartResponse;

public interface CartService {

    // 장바구니에 상품 추가 (수량 포함)
    void addItem(String userId, int productId, int quantity);

    // 장바구니 내의 상품 수량 변경
    void updateItemQuantity(String userId, int cartItemId, int quantity);

    // 장바구니 내의 상품 개별 삭제
    void deleteItem(String userId, int cartItemId);

    // 장바구니 전체 조회 + items + grandTotal
    CartResponse getCartItems(String userId);

    // 장바구니 비우기 (주문 완료)
    void clearCart(String userId);
}
