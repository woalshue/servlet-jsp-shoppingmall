package com.nhnacademy.shoppingmall.controller.admin.category;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryInvalidException;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.transaction.Transactional;
import java.util.Objects;

@RequestMapping(method = RequestMapping.Method.POST, value = "/admin/category/add.do")
@Transactional
public class AdminCategorySaveController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        String name = req.getParameter("name");
        if(Objects.isNull(name) || name.isBlank()) {
            throw new CategoryInvalidException("categoryName cannot be null or blank");
        }

        ProductService productService = (ProductService) req.getServletContext().getAttribute(ApplicationConst.PRODUCT_SERVICE);

        productService.saveCategory(name);

        return "redirect:/admin/category.do";
    }
}
