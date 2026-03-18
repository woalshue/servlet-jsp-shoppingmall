package com.nhnacademy.shoppingmall.controller.admin.order;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = "/admin/order.do")
@Transactional
public class AdminOrderController implements BaseController {

    private final int PAGE_SIZE = 5;


    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        OrderService orderService = (OrderService) req.getServletContext().getAttribute(ApplicationConst.ORDER_SERVICE);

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
}