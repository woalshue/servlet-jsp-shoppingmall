package com.nhnacademy.shoppingmall.controller.order;

import com.nhnacademy.shoppingmall.cart.domain.CartResponse;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.OrderInvalidException;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import com.nhnacademy.shoppingmall.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Objects;

@Slf4j
@Transactional
@RequestMapping(method = RequestMapping.Method.POST, value = "/order.do")
public class OrderController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        // JSP 에서 가져옴
        String deliveryAddressParam = req.getParameter("deliveryAddress");

        if (Objects.isNull(deliveryAddressParam) || deliveryAddressParam.isBlank()) {
            throw new OrderInvalidException("deliveryAddress cannot be null or blank");
        }

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        // 서비스 가져옴
        OrderService orderService = (OrderService) req.getServletContext().getAttribute(ApplicationConst.ORDER_SERVICE);
        CartService cartService = (CartService) req.getServletContext().getAttribute(ApplicationConst.CART_SERVICE);
        UserService userService = (UserService) req.getServletContext().getAttribute(ApplicationConst.USER_SERVICE);

        User user = userService.getUser(userSession.getUserId());

        // 장바구니 아이템 조회
        CartResponse cartResponse = cartService.getCartItems(userSession.getUserId());

        // 검증 (비어있으면 -> 예외(안에 뭐가 있어야 주문을 할 거 아닌가))
        if (cartResponse.getItems().isEmpty()) {
            throw new OrderInvalidException("cart is empty");
        }

        // CartItem -> OrderItem 으로 변환
        List<OrderItem> orderItems = cartResponse.getItems().stream()
                .map(cartItem -> new OrderItem(
                        cartItem.getProductId(),
                        0,
                        cartItem.getQuantity(),
                        cartItem.getPrice()
                )).toList();

        if (user.getUserPoint() < cartResponse.getGrandTotal()) {
            return "redirect:/cart.do?error=insufficientPoint";
        }

        // 주문 세이브 서비스 호출
        int orderId = orderService.saveOrder(userSession.getUserId(), deliveryAddressParam, orderItems);

        // 주문 성공 후 장바구니 비우기
        cartService.clearCart(userSession.getUserId());

        User updatedUser = userService.getUser(userSession.getUserId());
        UserSession updatedUserSession = UserSession.builder()
                .userId(updatedUser.getUserId())
                .userName(updatedUser.getUserName())
                .userAuth(updatedUser.getUserAuth())
                .userPoint(updatedUser.getUserPoint())
                .build();
        session.setAttribute(SessionConst.LOGIN_USER, updatedUserSession);

        log.debug("User {} ordered successfully - orderId = {}", userSession.getUserId(), orderId);

        return "redirect:/order/order_detail.do?orderId=%s".formatted(orderId);
    }
}
