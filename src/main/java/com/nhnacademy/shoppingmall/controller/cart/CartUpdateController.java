package com.nhnacademy.shoppingmall.controller.cart;

import com.nhnacademy.shoppingmall.cart.exception.CartItemInvalidException;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/cart/update.do")
@Transactional
public class CartUpdateController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        String cartItemIdParam = req.getParameter("cartItemId");
        String quantityParam = req.getParameter("quantity");

        int cartItemId;
        int quantity;

        try {
            cartItemId = Integer.parseInt(cartItemIdParam);
            quantity = Integer.parseInt(quantityParam);
        } catch (NumberFormatException e) {
            log.error("cartItemId: {}, quantity: {}", cartItemIdParam, quantityParam);
            throw new CartItemInvalidException("Error is occurred by invalid number format");
        }

        CartService cartService = (CartService) req.getServletContext().getAttribute(ApplicationConst.CART_SERVICE);
        cartService.updateItemQuantity(cartItemId, quantity);

        return "redirect:/cart.do";
    }
}
// todo : 지금 유저세션 가져와서 cartService.updateItemQuantity(userSession.getUserId(), cartItemId, quantity); 이런식으로 하지 않고있음
// 이러면 브라우저 개발자 도구로 바꿔버릴 수가 있음 (로그인 된 사용자가 ..)
/*
        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession)  session.getAttribute(SessionConst.LOGIN_USER);
 */