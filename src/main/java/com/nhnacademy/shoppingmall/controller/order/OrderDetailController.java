package com.nhnacademy.shoppingmall.controller.order;

import com.nhnacademy.shoppingmall.cart.exception.CartItemInvalidException;
import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.OrderInvalidException;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = "/order/order_detail.do")
@Transactional
public class OrderDetailController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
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

        OrderService orderService = (OrderService) req.getServletContext().getAttribute(ApplicationConst.ORDER_SERVICE);

        Order order = orderService.getOrder(orderId); // order 먼저 조회, 없으면 OrderNotFoundException 발생
        List<OrderItem> orderItems = orderService.getOrderItems(orderId);

        req.setAttribute("orderItems", orderItems);
        req.setAttribute("order", order);

        return "shop/order/order_detail";
    }
}
