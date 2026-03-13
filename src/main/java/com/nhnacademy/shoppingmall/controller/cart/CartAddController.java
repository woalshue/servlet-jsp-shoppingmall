package com.nhnacademy.shoppingmall.controller.cart;

import com.nhnacademy.shoppingmall.cart.exception.CartItemInvalidException;
import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.Objects;

@RequestMapping(method = RequestMapping.Method.POST, value = "/cart.do")
public class CartAddController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        String productIdParam = req.getParameter("productId");
        String quantityParam = req.getParameter("quantity");

        if (Objects.isNull(productIdParam) || productIdParam.isBlank()) {
            throw new CartItemInvalidException("product cannot be null or blank");
        }
        if (Objects.isNull(quantityParam) || quantityParam.isBlank()) {
            throw new CartItemInvalidException("product cannot be null or blank");
        }

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) req.getServletContext().getAttribute(ApplicationConst.CART_SERVICE);


        return "";
    }
}
