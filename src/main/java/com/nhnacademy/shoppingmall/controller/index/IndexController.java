package com.nhnacademy.shoppingmall.controller.index;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.List;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = {"/index.do"})
@Transactional
public class IndexController implements BaseController {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        ProductService productService = (ProductService) req.getServletContext().getAttribute(ApplicationConst.PRODUCT_SERVICE);
        List<Product> productList = productService.getProductList();
        req.setAttribute("productList", productList);

        return "shop/main/index";
    }
}