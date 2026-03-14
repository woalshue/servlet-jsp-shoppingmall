package com.nhnacademy.shoppingmall.controller.cart;

import com.nhnacademy.shoppingmall.cart.exception.CartItemInvalidException;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.transaction.Transactional;
import java.util.Objects;

@Transactional
@RequestMapping(method = RequestMapping.Method.POST, value = "/cart/delete.do")
public class CartDeleteController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        String cartItemIdParam = req.getParameter("cartItemId");
        if (Objects.isNull(cartItemIdParam) || cartItemIdParam.isBlank()) {
            throw new CartItemInvalidException("cartItemId cannot be null or blank");
        }

        int cartItemId;

        try {
            cartItemId = Integer.parseInt(cartItemIdParam);
        } catch (NumberFormatException e) {
            throw new CartItemInvalidException("");
        }

        CartService cartService = (CartService) req.getServletContext().getAttribute(ApplicationConst.CART_SERVICE);

        // TODO session.getUserId() 해줘서 넣는걸로 ...
        cartService.deleteItem(cartItemId);

        return "redirect:/cart.do";
    }
}
