package com.nhnacademy.shoppingmall.common.mvc.view;

import java.util.Objects;

/**
        //todo#6-1  prefix+viewNAme+postfix 반환 합니다.
        //todo#6-2 REDIRECT_PREFIX가 포함되어 있는지 체크 합니다.
        //todo#6-3 REDIRECT_PREFIX를 제외한 url을 반환 합니다.
        /*todo#6-4 viewName에
           /admin/경로가 포함되었다면 DEFAULT_ADMIN_LAYOUT 반환 합니다.
           /admin/경로가 포함되어 있지않다면 DEFAULT_SHOP_LAYOUT 반환 합니다.
 */

public class ViewResolver {

    public static final String DEFAULT_PREFIX = "/WEB-INF/views/";
    public static final String DEFAULT_POSTFIX = ".jsp";
    public static final String REDIRECT_PREFIX ="redirect:";
    public static final String DEFAULT_SHOP_LAYOUT = "/WEB-INF/views/layout/shop.jsp";
    public static final String DEFAULT_ADMIN_LAYOUT = "/WEB-INF/views/layout/admin.jsp";
    public static final String LAYOUT_CONTENT_HOLDER = "layout_content_holder";

    private final String prefix;
    private final String postfix;

    public ViewResolver() {
        this(DEFAULT_PREFIX,DEFAULT_POSTFIX);
    }

    public ViewResolver(String prefix, String postfix) {
        if (Objects.isNull(prefix) || prefix.isBlank()) {
            throw new IllegalArgumentException("prefix cannot be null or blank");
        }
        if (Objects.isNull(postfix) || postfix.isBlank()) {
            throw new IllegalArgumentException("postfix cannot be null or blank");
        }
        this.prefix = prefix;
        this.postfix = postfix;
    }

    public  String getPath(String viewName){
        if (Objects.isNull(viewName) || viewName.isBlank()) {
            throw new IllegalArgumentException("viewName cannot be null or blank");
        }
        if (viewName.startsWith("/")) {
            viewName = viewName.substring(1);
        }
        return String.format("%s%s%s", prefix, viewName, postfix);
    }

    public boolean isRedirect(String viewName){
        if (Objects.isNull(viewName) || viewName.isBlank()) {
            throw new IllegalArgumentException("viewName cannot be null or blank");
        }
        return viewName.toLowerCase().startsWith(REDIRECT_PREFIX);
    }

    public String getRedirectUrl(String viewName){
        if (Objects.isNull(viewName) || viewName.isBlank()) {
            throw new IllegalArgumentException("viewName cannot be null or blank");
        }
        return viewName.substring(REDIRECT_PREFIX.length());
    }

    public String getLayOut(String viewName){

        if (Objects.isNull(viewName) || viewName.isBlank()) {
            throw new IllegalArgumentException("viewName cannot be null or blank");
        }

        if (viewName.contains("/admin/") || viewName.contains("admin/")) {
            return DEFAULT_ADMIN_LAYOUT;
        }
        return DEFAULT_SHOP_LAYOUT;
    }
}
