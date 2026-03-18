package com.nhnacademy.shoppingmall.controller.admin.product;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.domain.ProductImage;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.List;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = "/admin/product/edit.do")
@Transactional
public class AdminProductEditController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {


        int productId;
        try {
            productId = Integer.parseInt(req.getParameter("productId"));
        } catch (NumberFormatException e) {
            log.debug("Error is occurred by formating productId parameter");
            throw new ProductInvalidException("invalid number format");
        }

        ProductService productService = (ProductService) req.getServletContext().getAttribute(ApplicationConst.PRODUCT_SERVICE);

        Product product = productService.getProduct(productId);
        List<Category> categoryList = productService.getCategories();
        List<Category> productCategoryList = productService.getProductCategories(productId);
        List<ProductImage> productImageList = productService.getProductImageList(productId);

        req.setAttribute("product", product);
        req.setAttribute("categoryList", categoryList);
        req.setAttribute("productImageList", productImageList);
        req.setAttribute("productCategoryList", productCategoryList); // 재민 추가함

        return "admin/product/product_edit";
    }
}
