package com.nhnacademy.shoppingmall.cart.repository;

import com.nhnacademy.shoppingmall.cart.domain.Cart;

public interface CartRepository {

    // 새 장바구니 생성 (데베에서 키 반환)
    int save(Cart cart);

    // 유저아이디로 해당 유저의 카트아이디 조회 (어차피 하나만 가지고 있을거임)
    int findCartIdByUserId(String userId);

    // 유저아이디로 해당 유저의 장바구니 삭제 (회원 탈퇴 등 시)
    int deleteCartByUserId(String userId);
}
