package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.exception.OrderInvalidException;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Objects;

@Slf4j
@RequestMapping("/admin/order")
@Controller
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    private final int PAGE_SIZE = 5;

    @GetMapping
    public String get(HttpServletRequest req) {

        String pageParam = req.getParameter("page");

        int page;
        try {
            page = Objects.isNull(pageParam) || pageParam.isBlank() ? 1 : Integer.parseInt(pageParam);
        } catch (NumberFormatException e) {
            log.error("NumberFormatException 발생 -> page = 1로 설정합니다.");
            page = 1;
        }

        // page, pagesise
        Page<Order> orderPage = orderService.getTotalOrders(page, PAGE_SIZE);
        req.setAttribute("orderPage", orderPage);

        return "admin/order/orders";
    }

    @PostMapping("/status")
    public String status(HttpServletRequest req) {

        String orderIdParam = req.getParameter("orderId");
        String statusParam = req.getParameter("status");

        Order.Status status;
        try {
            status = Order.Status.valueOf(statusParam);

        } catch (IllegalArgumentException e) {
            log.error("invalid status : {}, error while casting string to status", statusParam);
            throw new OrderInvalidException("invalid status value");
        }

        int orderId;
        try {
            orderId = Integer.parseInt(orderIdParam);
        } catch (NumberFormatException e) {
            log.error("error while formating orderId");
            throw new OrderInvalidException("Invalid number format");
        }

        if (orderId <= 0) {
            throw new OrderInvalidException("orderId cannot be negative or zero");
        }

        orderService.updateStatus(orderId, status);

        return "redirect:/admin/order";
    }

}