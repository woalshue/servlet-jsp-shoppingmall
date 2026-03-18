package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.domain.ProductImage;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryInvalidException;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;

@Slf4j
@Controller
@RequestMapping("/admin/product")
public class AdminProductController {

    @Autowired
    private ProductService productService;

    private final int PAGE_SIZE = 15;

    @GetMapping
    public String get(HttpServletRequest req) {

        String pageParam = req.getParameter("page");

        int page;
        try {
            page = Objects.isNull(pageParam) || pageParam.isBlank() ? 1 : Integer.parseInt(pageParam);
        } catch (NumberFormatException e) {
            log.error("NumberFormatException 발생 -> page = 1로 설정합니다");
            page = 1;
        }

        Page<Product> productPage = productService.getProducts(page, PAGE_SIZE);

        Map<Integer, List<Category>> categoryMap = new HashMap<>();
        for (Product product : productPage.getContent()) {
            List<Category> categories = productService.getProductCategories(product.productId());
            log.debug("productId: {}, categories: {}", product.productId(), categories);
            categoryMap.put(product.productId(), categories);
        }

        log.debug("productCategoryMap: {}", categoryMap);
        req.setAttribute("productPage", productPage);
        req.setAttribute("productCategoryMap", categoryMap);

        return "admin/product/products";
    }

    @GetMapping("/add")
    public String add(HttpServletRequest req) {

        List<Category> categoryList = productService.getCategories();

        req.setAttribute("categoryList", categoryList);

        return "admin/product/product_add";
    }

    @PostMapping("/add")
    public String save(HttpServletRequest req) {

        Product product;
        try {
            product = new Product(
                    req.getParameter("productName"),
                    req.getParameter("description"),
                    Integer.parseInt(req.getParameter("price")),
                    req.getParameter("thumbnail"),
                    Integer.parseInt(req.getParameter("stock")),
                    req.getParameter("vendor")
            );
        } catch (NumberFormatException e) {
            log.debug("Product instance had error while formating parameter -> initialize product to null");
            throw new ProductInvalidException("invalid number format");
        }

        String[] categoryIdsArray = req.getParameterValues("categoryIds");
        List<Integer> categoryIds = Objects.isNull(categoryIdsArray) ? List.of() : Arrays.stream(categoryIdsArray).map(Integer::parseInt).toList();

        String[] imageUrlArray = req.getParameterValues("imageUrls");
        List<String> imageUrls = Objects.isNull(imageUrlArray) ? List.of() : Arrays.asList(imageUrlArray);

        try {
            productService.saveProduct(product, categoryIds, imageUrls);
        } catch (CategoryInvalidException e) {
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("categoryList", productService.getCategories());

            return "admin/product/product_add";
        }

        return "redirect:/admin/product";
    }

    @GetMapping("/edit")
    public String edit(HttpServletRequest req) {
        int productId;
        try {
            productId = Integer.parseInt(req.getParameter("productId"));
        } catch (NumberFormatException e) {
            log.debug("Error is occurred by formating productId parameter");
            throw new ProductInvalidException("invalid number format");
        }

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

    @PostMapping("/edit")
    public String update(HttpServletRequest req) {

        int productId;
        try {
            productId = Integer.parseInt(req.getParameter("productId"));
        } catch (NumberFormatException e){
            log.error("error while formating productId");
            throw new ProductInvalidException("invalid number format");
        }
        Product existProduct = productService.getProduct(productId);

        Product product;
        try {
            product = new Product(
                    productId,
                    req.getParameter("productName"),
                    req.getParameter("description"),
                    Integer.parseInt(req.getParameter("price")),
                    req.getParameter("thumbnail"),
                    Integer.parseInt(req.getParameter("stock")),
                    existProduct.createdAt(),
                    req.getParameter("vendor")
            );
        } catch (NumberFormatException e) {
            log.error("error while formating product instance");
            throw new ProductInvalidException("invalid number format");
        }


        String[] categoryIdsArray = req.getParameterValues("categoryIds"); // todo jsp에서 categoryIds 만 보내기
        List<Integer> categoryIds = Objects.isNull(categoryIdsArray) ? List.of() : Arrays.stream(categoryIdsArray).map(Integer::parseInt).toList();

        String[] imageUrlArray = req.getParameterValues("imageUrls");
        List<String> imageUrls = Objects.isNull(imageUrlArray) ? List.of() : Arrays.asList(imageUrlArray);

        try {
            productService.updateProduct(product, categoryIds, imageUrls);
        } catch (CategoryInvalidException e) {
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("categoryList", productService.getCategories());

            return "admin/product/product_edit";
        }

        return "redirect:/admin/product";
    }

    @PostMapping("/stock")
    public String stock(HttpServletRequest req) {
        String productIdParam = req.getParameter("productId");
        String quantityParam = req.getParameter("quantity");

        if (Objects.isNull(productIdParam) || productIdParam.isBlank()) {
            throw new ProductInvalidException("productId cannot be null or blank");
        }
        if (Objects.isNull(quantityParam) || quantityParam.isBlank()) {
            throw new ProductInvalidException("quantity cannot be null or blank");
        }

        int productId;
        int quantity;
        try {
            productId = Integer.parseInt(productIdParam);
            quantity = Integer.parseInt(quantityParam);
        } catch (NumberFormatException e) {
            log.error("Invalid parameter productId: {}, quantity: {}", productIdParam, quantityParam);
            throw new ProductInvalidException("invalid number format");
        }

        productService.updateProductStock(productId, quantity);

        return "redirect:/admin/product";
    }

    @PostMapping("/delete")
    public String delete(HttpServletRequest req) {

        int productId;
        try {
            productId = Integer.parseInt(req.getParameter("productId"));
        } catch (NumberFormatException e) {
            log.error("error while formating productId");
            throw new ProductInvalidException("invalid number format");
        }

        productService.deleteProduct(productId);

        return "redirect:/admin/product";
    }




}
