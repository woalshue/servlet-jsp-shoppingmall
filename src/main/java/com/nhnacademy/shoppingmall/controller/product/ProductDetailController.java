package com.nhnacademy.shoppingmall.controller.product;

import com.nhnacademy.shoppingmall.common.session.SessionService;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.domain.ProductImage;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Controller
@RequestMapping
public class ProductDetailController {

    @Autowired
    private ProductService productService;

    @Autowired
    private SessionService sessionService;

    @GetMapping("/product")
    public String execute(HttpServletRequest req) {

        String productIdParam = req.getParameter("productId");
        if (Objects.isNull(productIdParam) || productIdParam.isBlank()) {
            throw new ProductInvalidException("productIdParam cannot be null OR blank");
        }

        int productId;
        try {
            productId = Integer.parseInt(productIdParam);
        } catch (NumberFormatException e) {
            log.error("Invalid parameter - productId: {}", productIdParam);
            throw new ProductInvalidException("productId is invalid format");
        }

        HttpSession session = req.getSession(true);

        this.sessionService.addRecentProduct(session, productId);

        Product product = productService.getProduct(productId);
        List<ProductImage> productImageList = productService.getProductImageList(productId);

        List<Category> productCategories = productService.getProductCategories(productId);


        req.setAttribute("productCategories", productCategories);
        req.setAttribute("product", product);
        req.setAttribute("productImageList", productImageList);

        return "shop/product/product_detail";
    }
}
