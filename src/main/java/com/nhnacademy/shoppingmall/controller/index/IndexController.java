package com.nhnacademy.shoppingmall.controller.index;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.*;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = {"/index.do"})
@Transactional
public class IndexController implements BaseController {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        ProductService productService = (ProductService) req.getServletContext().getAttribute(ApplicationConst.PRODUCT_SERVICE);

        String keyword = req.getParameter("keyword");

        List<Product> productList;

        // keyword가 널이면 -> 검색을 안 한 것
        if (Objects.isNull(keyword) || keyword.isBlank()) {
            productList = productService.getProductList(); // 그냥 가져옴
        } else {
            productList = productService.searchProductsByKeyword(keyword);
        }

        Map<Integer, List<Category>> productCategoryMap = new HashMap<>();
        for (Product product : productList) {
            List<Category> categories = productService.getProductCategories(product.productId());
            productCategoryMap.put(product.productId(), categories);
        }

        @SuppressWarnings("unchecked")
        List<Integer> recentProductIds = (List<Integer>) req.getSession(true).getAttribute("recentProducts");
        List<Product> recentProductList = new ArrayList<>();

        if (Objects.nonNull(recentProductIds)) {
            for (int recentProductId : recentProductIds) {
                Product recentProduct = productService.getProduct(recentProductId);
                if (Objects.nonNull(recentProduct)) {
                    recentProductList.add(recentProduct);
                }
            }
        }

        req.setAttribute("recentProductList", recentProductList);

        req.setAttribute("recentProducts", recentProductIds);
        req.setAttribute("productList", productList);
        req.setAttribute("productCategoryMap", productCategoryMap);
        req.setAttribute("keyword", keyword);

        return "shop/main/index";
    }
}

