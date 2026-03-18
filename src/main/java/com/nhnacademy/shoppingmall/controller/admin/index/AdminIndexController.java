package com.nhnacademy.shoppingmall.controller.admin.index;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = "/admin/index.do")
@Transactional
public class AdminIndexController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        UserService userService = (UserService) req.getServletContext().getAttribute(ApplicationConst.USER_SERVICE);

        ProductService productService = (ProductService) req.getServletContext().getAttribute(ApplicationConst.PRODUCT_SERVICE);

        OrderService orderService = (OrderService) req.getServletContext().getAttribute(ApplicationConst.ORDER_SERVICE);

        req.setAttribute("userTotalCount", userService.totalCount());
        req.setAttribute("productTotalCount", productService.totalCount());
        req.setAttribute("orderTotalCount", orderService.totalCount());
        req.setAttribute("confirmedTotalCount", orderService.confirmedTotalCount());
        req.setAttribute("shippingTotalCount", orderService.shippingTotalCount());
        req.setAttribute("deliveredTotalCount", orderService.deliveredTotalCount());
        req.setAttribute("cancelledTotalCount", orderService.cancelledTotalCount());

        return "admin/index";
    }
}
