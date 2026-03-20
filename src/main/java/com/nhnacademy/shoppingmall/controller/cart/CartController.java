package com.nhnacademy.shoppingmall.controller.cart;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.cart.domain.CartResponse;
import com.nhnacademy.shoppingmall.cart.exception.CartItemInvalidException;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Objects;

@Slf4j
@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private AddressService addressService;

    @Autowired
    private ProductService productService;

    @GetMapping
    public String get(HttpServletRequest req) {

        HttpSession session = req.getSession(false); // 세션
        if (Objects.isNull(session) || Objects.isNull(session.getAttribute(SessionConst.LOGIN_USER))) {
            return "redirect:/login";
        }

        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER); // 로그인 User

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new CartItemInvalidException("userId cannot be null or blank");
        }

        CartResponse cartResponse = cartService.getCartItems(userId); // 장바구니

        List<Address> userAddresses = addressService.getUserAddresses(userSession.getUserId());

        req.setAttribute("cartResponse", cartResponse);
        req.setAttribute("userAddresses", userAddresses);

        return "shop/cart/cart";
    }

    @PostMapping
    public String add(HttpServletRequest req) {

        // 세션에서 로그인 유저 정보 가져오는 것
        HttpSession session = req.getSession(false);

        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String productIdParam = req.getParameter("productId");
        String quantityParam = req.getParameter("quantity");

        if (Objects.isNull(productIdParam) || productIdParam.isBlank()) {
            throw new CartItemInvalidException("product cannot be null or blank");
        }
        if (Objects.isNull(quantityParam) || quantityParam.isBlank()) {
            throw new CartItemInvalidException("quantity cannot be null or blank");
        }

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new CartItemInvalidException("userId cannot be null or blank");
        }

        int productId;
        int quantity;

        try {
            productId = Integer.parseInt(productIdParam);
            quantity = Integer.parseInt(quantityParam);
        } catch (NumberFormatException e) {
            log.error("Invalid parameter: productId: {}, quantity: {}", productIdParam, quantityParam);
            throw new CartItemInvalidException("Error is occurred by invalid number format");
        }

        Product product = productService.getProduct(productId);
        if (Objects.isNull(product)) {
            throw new CartItemInvalidException("product is null(상품이 존재하지 않습니다.");
        }
        if (product.stock() < quantity) {
            return "redirect:/product?productId=%s&error=outOfStock".formatted(productId);
        }
        if (productId <= 0) {
            throw new CartItemInvalidException("productId cannot be negative or zero");
        }
        if (quantity <= 0) {
            throw new CartItemInvalidException("quantity cannot be negative or zero");
        }
        // 서비스 실행
        cartService.addItem(userId, productId, quantity);

        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(HttpServletRequest req) {

        HttpSession session = req.getSession();
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String cartItemIdParam = req.getParameter("cartItemId");
        String quantityParam = req.getParameter("quantity");

        if (Objects.isNull(cartItemIdParam) || cartItemIdParam.isBlank()) {
            throw new CartItemInvalidException("cartItemId cannot be null or blank");
        }

        if (Objects.isNull(quantityParam) || quantityParam.isBlank()) {
            throw new CartItemInvalidException("quantity cannot be null or blank");
        }

        int cartItemId;
        int quantity;

        try {
            cartItemId = Integer.parseInt(cartItemIdParam);
            quantity = Integer.parseInt(quantityParam);
        } catch (NumberFormatException e) {
            log.error("cartItemId: {}, quantity: {}", cartItemIdParam, quantityParam);
            throw new CartItemInvalidException("Error is occurred by invalid number format");
        }
        if (cartItemId <= 0) {
            throw new CartItemInvalidException("cartItemId cannot be negative or zero");
        }

        cartService.updateItemQuantity(userSession.getUserId(), cartItemId, quantity);

        return "redirect:/cart";
    }

    @PostMapping("/delete")
    public String delete(HttpServletRequest req) {

        HttpSession session = req.getSession(false); // 세션
        if (Objects.isNull(session) || Objects.isNull(session.getAttribute(SessionConst.LOGIN_USER))) {
            return "redirect:/login";
        }

        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER); // 로그인 User

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new CartItemInvalidException("userId cannot be null or blank");
        }

        String cartItemIdParam = req.getParameter("cartItemId");
        if (Objects.isNull(cartItemIdParam) || cartItemIdParam.isBlank()) {
            throw new CartItemInvalidException("cartItemId cannot be null or blank");
        }

        int cartItemId;

        try {
            cartItemId = Integer.parseInt(cartItemIdParam);
        } catch (NumberFormatException e) {
            throw new CartItemInvalidException("error while parsing cartItemIdParam");
        }
        if (cartItemId <= 0) {
            throw new CartItemInvalidException("cartItemId cannot be negative or zero");
        }

        cartService.deleteItem(userId, cartItemId);

        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clear(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new CartItemInvalidException("userId cannot be null or blank");
        }

        cartService.clearCart(userId);

        log.debug("User {}의 카트가 비워졌습니다.", userId);

        return "redirect:/cart";
    }
}
