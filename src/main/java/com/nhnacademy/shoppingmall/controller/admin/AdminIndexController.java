package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
@RequestMapping("/admin/index")
public class AdminIndexController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String execute(HttpServletRequest req) {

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
