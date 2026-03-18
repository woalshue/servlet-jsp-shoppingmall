package com.nhnacademy.shoppingmall.controller.order;

import com.nhnacademy.shoppingmall.cart.domain.CartResponse;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.order.domain.Order;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;


import java.util.List;
import java.util.Objects;

@Slf4j
@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    @Autowired
    UserService userService;

    @PostMapping
    public String post(HttpServletRequest req, HttpServletResponse resp) {

        // JSP 에서 가져옴
        String deliveryAddressParam = req.getParameter("deliveryAddress");

        if (Objects.isNull(deliveryAddressParam) || deliveryAddressParam.isBlank()) {
            throw new OrderInvalidException("deliveryAddress cannot be null or blank");
        }

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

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
            return "redirect:/cart?error=insufficientPoint";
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

        return "redirect:/order/order_detail?orderId=%s".formatted(orderId);
    }

    @GetMapping("/order_detail")
    public String detailGet(HttpServletRequest req) {

        String orderIdParam = req.getParameter("orderId");

        if(Objects.isNull(orderIdParam) || orderIdParam.isBlank()) {
            throw new OrderInvalidException("orderIdParam is null OR blank");
        }

        int orderId;
        try {
            orderId = Integer.parseInt(orderIdParam);
        } catch (NumberFormatException e) {
            log.error("Invalid parameter: orderId: {}: ", orderIdParam);
            throw new OrderInvalidException("Error is occurred by invalid number format");
        }

        Order order = orderService.getOrder(orderId); // order 먼저 조회, 없으면 OrderNotFoundException 발생
        List<OrderItem> orderItems = orderService.getOrderItems(orderId);

        req.setAttribute("orderItems", orderItems);
        req.setAttribute("order", order);

        return "shop/order/order_detail";
    }
}
