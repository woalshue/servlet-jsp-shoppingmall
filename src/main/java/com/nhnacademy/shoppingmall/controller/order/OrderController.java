package com.nhnacademy.shoppingmall.controller.order;

import com.nhnacademy.shoppingmall.cart.domain.CartResponse;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.OrderInvalidException;
import com.nhnacademy.shoppingmall.order.exception.OrderItemException;
import com.nhnacademy.shoppingmall.order.exception.OrderItemInvalidException;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.point.exception.InsufficientPointException;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import com.nhnacademy.shoppingmall.user.exception.UserInvalidException;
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


import java.util.*;

@Slf4j
@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @PostMapping
    public String post(HttpServletRequest req) {

        // JSP 에서 가져옴
        String deliveryAddressParam = req.getParameter("deliveryAddress");

        if (Objects.isNull(deliveryAddressParam) || deliveryAddressParam.isBlank()) {
            throw new OrderInvalidException("deliveryAddress cannot be null or blank");
        }

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new UserInvalidException("userId cannot be null or blank");
        }

        // 비즈니스 로직 OrderService의 placeOrder 메서드로 분리함!
        try {
            int orderId = this.orderService.placeOrder(userId, deliveryAddressParam);

            refreshSession(req, userId);

            log.debug("User {} ordered successfully - orderId = {}", userId, orderId);

            return "redirect:/order/order_detail?orderId=%s".formatted(orderId);

        } catch (InsufficientPointException e) {
            return "redirect:/cart?error=insufficientPoint";
        } catch (OrderItemException e) {
            return "redirect:/cart?error=outOfStock";
        } catch (OrderInvalidException e) {
            return "redirect:/cart?error=orderFailed";
        }
    }

    @GetMapping("/order_detail")
    public String detailGet(HttpServletRequest req) {

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new UserInvalidException("userId cannot be null or blank");
        }

        String orderIdParam = req.getParameter("orderId");

        if (Objects.isNull(orderIdParam) || orderIdParam.isBlank()) {
            throw new OrderInvalidException("orderIdParam is null OR blank");
        }

        int orderId;
        try {
            orderId = Integer.parseInt(orderIdParam);
        } catch (NumberFormatException e) {
            log.error("Invalid parameter: orderId: {}: ", orderIdParam);
            throw new OrderInvalidException("Error is occurred by invalid number format");
        }

        Order order = orderService.getOrder(orderId, userId); // order 먼저 조회, 없으면 OrderNotFoundException 발생
        List<OrderItem> orderItems = orderService.getOrderItems(orderId, userId);

        Map<Integer, String> productNameMap = this.productService.getProductNameMap(orderItems);

        req.setAttribute("productNameMap", productNameMap);
        req.setAttribute("orderItems", orderItems);
        req.setAttribute("order", order);

        return "shop/order/order_detail";
    }

    private void refreshSession(HttpServletRequest req, String userId) {
        User updatedUser = userService.getUser(userId);
        UserSession updatedUserSession = UserSession.builder()
                .userId(updatedUser.getUserId())
                .userName(updatedUser.getUserName())
                .userAuth(updatedUser.getUserAuth())
                .userPoint(updatedUser.getUserPoint())
                .build();
        req.getSession().setAttribute(SessionConst.LOGIN_USER, updatedUserSession);
    }
}
