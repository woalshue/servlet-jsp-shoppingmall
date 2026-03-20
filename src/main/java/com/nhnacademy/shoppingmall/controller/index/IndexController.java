package com.nhnacademy.shoppingmall.controller.index;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;

@Slf4j
@RequestMapping("/index")
@Controller
public class IndexController {

    private final int PAGE_SIZE = 6;

    @Autowired
    private ProductService productService;

    @GetMapping()
    public String get(HttpServletRequest req) {
        String keyword = req.getParameter("keyword");
        String categoryIdParam = req.getParameter("categoryId");
        String pageParam = req.getParameter("page");

        log.debug("categoryIdParam: {}", categoryIdParam);
        int page;
        try {
            page = Objects.isNull(pageParam) || pageParam.isBlank() ? 1 : Integer.parseInt(pageParam);
        } catch (NumberFormatException e) {
            log.error("NumberFormatException 발생 -> page = 1로 설정합니다.");
            page = 1;
        }

        Integer categoryId = null;
        try {
            if (Objects.nonNull(categoryIdParam) && !categoryIdParam.isBlank()) {
                categoryId = Integer.parseInt(categoryIdParam);
                log.debug("categoryId: {}", categoryIdParam);
            }
        } catch (NumberFormatException e) {
            categoryId = null;
        }

        // 이 부분까지도 categoryId는 널일 수 있음

        if(Objects.nonNull(categoryId) && categoryId <= 0) {
            throw new ProductInvalidException("categoryId cannot be negative or zero");
        }

        Page<Product> productPage;
        if (Objects.nonNull(keyword) && !keyword.isBlank()) {
            // 검색
            productPage = this.productService.searchProducts(keyword, page, PAGE_SIZE);
        } else if (Objects.nonNull(categoryId)) {
            // 카테고리 필터
            productPage = this.productService.getProductsByCategory(categoryId, page, PAGE_SIZE);
        } else {
            // 전체임
            productPage = this.productService.getProducts(page, PAGE_SIZE);
        }

        Map<Integer, List<Category>> productCategoryMap = productService.getProductCategoriesMap(productPage.getContent());

        // 창희형이 힘들게 만든 최근 본 상품 로직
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

        // 카테고리 목록 (사이드 바 용도)
        List<Category> categoryList = this.productService.getCategories();

        req.setAttribute("productPage", productPage);
        req.setAttribute("productCategoryMap", productCategoryMap);
        req.setAttribute("categoryList", categoryList);
        req.setAttribute("categoryId", categoryId);
        req.setAttribute("keyword", keyword);
        req.setAttribute("recentProductList", recentProductList);
        req.setAttribute("recentProducts", recentProductIds);

        return "shop/main/index";
    }
}

