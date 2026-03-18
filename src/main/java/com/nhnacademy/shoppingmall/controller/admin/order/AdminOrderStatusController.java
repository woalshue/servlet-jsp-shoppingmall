package com.nhnacademy.shoppingmall.controller.admin.order;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.exception.OrderInvalidException;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/admin/order/status.do")
@Transactional
public class AdminOrderStatusController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        OrderService orderService = (OrderService) req.getServletContext().getAttribute(ApplicationConst.ORDER_SERVICE);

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

        // TODO (재민) 나중에 '팝업' 생각해서 리턴 분기하는걸로 (1인지 0인지 성공 여부에 따라)
        int isSuccess = orderService.updateStatus(orderId, status);

        return "redirect:/admin/order.do";
    }
}
