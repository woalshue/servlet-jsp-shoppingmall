package com.nhnacademy.shoppingmall.common.session;

import com.nhnacademy.shoppingmall.cart.domain.CartViewDto;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;

public interface SessionService {

    void setLoginUser(HttpSession session, UserSession userSession);

    UserSession getLoginUser(HttpSession session);

    void removeLoginUser(HttpSession session);

    boolean isLoggedIn(HttpSession session);

    void setCart(HttpSession session, Map<Integer, CartViewDto> cart);

    Map<Integer, CartViewDto> getCart(HttpSession session);

    void clearCart(HttpSession session);

    void addCartItem(HttpSession session, int productId, String productName, int price, int quantity);

    void updateCartItem(HttpSession session, int productId, int quantity);

    void removeCartItem(HttpSession session, int productId);

    void addRecentProduct(HttpSession session, int productId);

    List<Integer> getRecentProducts(HttpSession session);
}
