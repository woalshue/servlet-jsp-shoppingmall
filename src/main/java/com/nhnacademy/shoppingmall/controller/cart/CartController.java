package com.nhnacademy.shoppingmall.controller.cart;

import com.nhnacademy.shoppingmall.cart.domain.CartResponse;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.transaction.Transactional;
import java.util.Objects;

@Transactional
@RequestMapping(method = RequestMapping.Method.GET, value = "/cart.do")
public class CartController implements BaseController {

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) {

        HttpSession session = request.getSession(false); // 세션
        if (Objects.isNull(session) || Objects.isNull(session.getAttribute(SessionConst.LOGIN_USER))) {
            return "redirect:/login.do";
        }

        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER); // 로그인 User

        CartService cartService = (CartService) request.getServletContext().getAttribute(ApplicationConst.CART_SERVICE);

        CartResponse cartResponse = cartService.getCartItems(userSession.getUserId()); // 장바구니

        request.setAttribute("cartResponse", cartResponse);

        return "shop/cart/cart";
    }
}
