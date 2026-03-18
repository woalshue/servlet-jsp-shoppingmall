package com.nhnacademy.shoppingmall.controller.admin.category;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryInvalidException;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/admin/category/delete.do")
@Transactional
public class AdminCategoryDeleteController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        ProductService productService = (ProductService) req.getServletContext().getAttribute(ApplicationConst.PRODUCT_SERVICE);

        int categoryIdParam;
        try {
            categoryIdParam = Integer.parseInt(req.getParameter("categoryId"));
        } catch (NumberFormatException e) {
            throw new CategoryInvalidException("Formating categoryId to int errored");
        }

        productService.deleteCategory(categoryIdParam);

        return "redirect:/admin/category.do";
    }
}
