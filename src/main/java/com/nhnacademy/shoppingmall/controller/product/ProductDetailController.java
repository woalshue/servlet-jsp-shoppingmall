package com.nhnacademy.shoppingmall.controller.product;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.domain.ProductImage;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Generated;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Objects;

@Slf4j
@Transactional
@RequestMapping(method = RequestMapping.Method.GET, value = "/product.do")
public class ProductDetailController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        String productIdParam = req.getParameter("productId");
        if(Objects.isNull(productIdParam) || productIdParam.isBlank()) {
            throw new ProductInvalidException("productIdParam cannot be null OR blank");
        }

        int productId;
        try {
            productId = Integer.parseInt(productIdParam);
        } catch (NumberFormatException e) {
            log.error("Invalid parameter - productId: {}", productIdParam);
            throw new ProductInvalidException("productId is invalid format");
        }

        ProductService productService = (ProductService) req.getServletContext().getAttribute(ApplicationConst.PRODUCT_SERVICE);

        Product product = productService.getProduct(productId);
        List<ProductImage> productImageList = productService.getProductImageList(productId);

        req.setAttribute("product", product);
        req.setAttribute("productImageList", productImageList);

        return "shop/product/product_detail";
    }
}
