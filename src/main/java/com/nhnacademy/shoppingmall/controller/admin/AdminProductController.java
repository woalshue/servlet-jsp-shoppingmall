package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = "/admin/product.do")
@Transactional
public class AdminProductController implements BaseController {

    private final int PAGE_SIZE = 5;

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        String pageParam = req.getParameter("page");

        int page;
        try {
            page = Objects.isNull(pageParam) || pageParam.isBlank() ? 1 : Integer.parseInt(pageParam);
        } catch (NumberFormatException e) {
            log.error("NumberFormatException 발생 -> page = 1로 설정합니다");
            page = 1;
        }

        ProductService productService = (ProductService) req.getServletContext().getAttribute(ApplicationConst.PRODUCT_SERVICE);

        Page<Product> productPage = productService.getProducts(page, PAGE_SIZE);

        req.setAttribute("productPage", productPage);

        return "admin/product/products";
    }
}
