package com.nhnacademy.shoppingmall.common.session.impl;

import com.nhnacademy.shoppingmall.cart.domain.CartViewDto;
import com.nhnacademy.shoppingmall.common.session.SessionService;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SessionServiceImpl implements SessionService {

    private static final String CART_KEY = "cart";
    private static final String RECENT_PRODUCT_KEY = "recentProducts";
    private static final int MAX_RECENT_PRODUCTS = 5;


    @Override
    public void setLoginUser(HttpSession session, UserSession userSession) {
        session.setAttribute(SessionConst.LOGIN_USER, userSession);
    }

    @Override
    public UserSession getLoginUser(HttpSession session) {
        return (UserSession) session.getAttribute(SessionConst.LOGIN_USER);
    }

    // TODO (재민) 세션 무효화 지점 고민할것
    @Override
    public void removeLoginUser(HttpSession session) {
        session.removeAttribute(SessionConst.LOGIN_USER);
    }

    @Override
    public boolean isLoggedIn(HttpSession session) {
        return Objects.nonNull(session) && Objects.nonNull(getLoginUser(session));
    }

    @Override
    public void setCart(HttpSession session, Map<Integer, CartViewDto> cart) {
        session.setAttribute(CART_KEY, cart);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<Integer, CartViewDto> getCart(HttpSession session) {

        Map<Integer, CartViewDto> cart = (Map<Integer, CartViewDto>) session.getAttribute(CART_KEY);
        if (Objects.isNull(cart)) {
            cart = new LinkedHashMap<>(); // 일단 위 아래 막아놓은듯
            setCart(session, cart);
        }
        return cart;
    }

    @Override
    public void clearCart(HttpSession session) {
        session.setAttribute(CART_KEY, new LinkedHashMap<>()); // 해당 카트키의 요소 new 해서 클리어 하는 방식 옳은지 고민해볼것
    }

    @Override
    public void addCartItem(HttpSession session, int productId, String productName, int price, int quantity) {

        Map<Integer, CartViewDto> cart = getCart(session);

        // map.merge(key, 기본값, 람다)
        // 키 없으면 -> 기본값
        // 키 있으면 람다
        cart.merge(productId,
                new CartViewDto(null, productId, productName, price, quantity, price * quantity), // 추가
                (existing, newItem) -> new CartViewDto( // 수정
                        existing.getCartItemId(),
                        productId,
                        productName,
                        price,
                        existing.getQuantity() + quantity,
                        price * (existing.getQuantity() + quantity)));

        setCart(session, cart);
    }

    @Override
    public void updateCartItem(HttpSession session, int productId, int quantity) {

        Map<Integer, CartViewDto> cart = getCart(session);

        // map,computeIfPresent(key, (k, existing) -> newValue)
        // key 없으면 아무것도 안함, key 있으면 람다 실행 후 null 반환하면 해당 키 삭제
        cart.computeIfPresent(productId, (key, existing) -> new CartViewDto(
                existing.getCartItemId(),
                productId,
                existing.getProductName(),
                existing.getPrice(),
                quantity,
                existing.getPrice() * quantity
        ));
        setCart(session, cart);
    }

    @Override
    public void removeCartItem(HttpSession session, int productId) {

        Map<Integer, CartViewDto> cart = getCart(session);

        cart.remove(productId);
        setCart(session, cart);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addRecentProduct(HttpSession session, int productId) {

        List<Integer> recentProducts = (List<Integer>) session.getAttribute(RECENT_PRODUCT_KEY);

        if (Objects.isNull(recentProducts)) {
            recentProducts = new ArrayList<>();
        }

        recentProducts.remove(Integer.valueOf(productId));
        recentProducts.add(0, productId);

        if (recentProducts.size() > MAX_RECENT_PRODUCTS) {
            recentProducts = new ArrayList<>(recentProducts.subList(0, MAX_RECENT_PRODUCTS));
        }
        session.setAttribute(RECENT_PRODUCT_KEY, recentProducts);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Integer> getRecentProducts(HttpSession session) {
        List<Integer> recentProducts = (List<Integer>) session.getAttribute(RECENT_PRODUCT_KEY);
        return Objects.isNull(recentProducts) ? new ArrayList<>() : recentProducts;
    }
}
