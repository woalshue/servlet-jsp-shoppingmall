package com.nhnacademy.shoppingmall.controller.cart;

import com.nhnacademy.shoppingmall.cart.exception.CartItemInvalidException;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.io.IOException;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/cart.do")
@Transactional
public class CartAddController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        String productIdParam = req.getParameter("productId");
        String quantityParam = req.getParameter("quantity");

        if (Objects.isNull(productIdParam) || productIdParam.isBlank()) {
            throw new CartItemInvalidException("product cannot be null or blank");
        }
        if (Objects.isNull(quantityParam) || quantityParam.isBlank()) {
            throw new CartItemInvalidException("quantity cannot be null or blank");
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

        // 세션에서 로그인 유저 정보 가져오는 것
        HttpSession session = req.getSession(false);

        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        // 서비스 호출하는것
        CartService cartService = (CartService) req.getServletContext().getAttribute(ApplicationConst.CART_SERVICE);

        // 서비스 실행
        cartService.addItem(userSession.getUserId(), productId, quantity);

        return "redirect:/cart.do";
    }
}
