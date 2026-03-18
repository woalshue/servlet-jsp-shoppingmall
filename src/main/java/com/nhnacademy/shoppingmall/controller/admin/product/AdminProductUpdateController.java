package com.nhnacademy.shoppingmall.controller.admin.product;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryInvalidException;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Slf4j
@Transactional
@RequestMapping(method = RequestMapping.Method.POST, value = "/admin/product/edit.do")
public class AdminProductUpdateController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        ProductService productService = (ProductService) req.getServletContext().getAttribute(ApplicationConst.PRODUCT_SERVICE);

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

        return "redirect:/admin/product.do";
    }
}
