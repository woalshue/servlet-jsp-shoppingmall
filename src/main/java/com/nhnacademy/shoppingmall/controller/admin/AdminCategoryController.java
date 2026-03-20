package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryInvalidException;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/admin/category")
public class AdminCategoryController  {

    @Autowired
    private ProductService productService;

    @GetMapping
    public String execute(HttpServletRequest req) {

        List<Category> categoryList =  productService.getCategories();

        req.setAttribute("categoryList", categoryList);

        return "admin/category/category";
    }

    @PostMapping("/add")
    public String save(HttpServletRequest req) {

        String name = req.getParameter("name");
        if(Objects.isNull(name) || name.isBlank()) {
            throw new CategoryInvalidException("categoryName cannot be null or blank");
        }
        productService.saveCategory(name);

        return "redirect:/admin/category";
    }

    @PostMapping("/delete")
    public String delete(HttpServletRequest req) {

        String categoryIdParam = req.getParameter("categoryId");

        int categoryId;
        try {
            categoryId = Integer.parseInt(categoryIdParam);
        } catch (NumberFormatException e) {
            throw new CategoryInvalidException("Formating categoryId to int errored");
        }
        if (categoryId <= 0) {
            throw new CategoryInvalidException("categoryId cannot be negative or zero");
        }

        productService.deleteCategory(categoryId);

        return "redirect:/admin/category";
    }

}
