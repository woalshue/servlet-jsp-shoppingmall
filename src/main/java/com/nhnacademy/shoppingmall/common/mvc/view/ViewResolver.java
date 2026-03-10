package com.nhnacademy.shoppingmall.common.mvc.view;

import java.util.Objects;

// 컨트롤러가 '이 화면 보여줘' 라고 viewName을 던지면, 실제 서버 안의 어느 경로에 파일이 있는지 조립하거나, 아예 다른 주소로 리다이렉트 할 지 결정하는 역할
public class ViewResolver {

    // 뷰 파일의 실제 물리적 위치를 숨기기 위한 설정
    // 사용자는 index 라고만 요청하지만, 실제로는 /WEB-INF/views/index.jsp를 찾게 됨
    // WEB-INF 폴더 안에 두는 이유는 브라우저가 주소창에 직접 쳐서 JSP에 접근하는 것을 막고, 반드시 컨트롤러를 거쳐야만 볼 수 있게 보안을 강화하기 위함
    public static final String DEFAULT_PREFIX = "/WEB-INF/views/";
    public static final String DEFAULT_POSTFIX = ".jsp";

    // redirect 라는 문자열이 붙으면 화면을 그리는 것이 아니라, 다른 주소로 리다이렉트 시키라는.
    public static final String REDIRECT_PREFIX = "redirect:";

    public static final String DEFAULT_SHOP_LAYOUT = "/WEB-INF/views/layout/shop.jsp";
    public static final String DEFAULT_ADMIN_LAYOUT = "/WEB-INF/views/layout/admin.jsp";

    // JSP 내부에서 여기가 실제 내용이 들어갈 자리야 라고 표시할 때 사용되는 Key 값이 됨
    public static final String LAYOUT_CONTENT_HOLDER = "layout_content_holder";

    private final String prefix;
    private final String postfix;

    public ViewResolver() {
        this(DEFAULT_PREFIX, DEFAULT_POSTFIX);
    }

    public ViewResolver(String prefix, String postfix) {
        this.prefix = prefix;
        this.postfix = postfix;
    }

    public String getPath(String viewName) {
        //todo#6-1  prefix+viewNAme+postfix 반환 합니다.

        // viewName이 / 로 시작할 경우 prefix와 겹치지 않게 하려고
        String path = viewName.startsWith("/") ? viewName.substring(1) : viewName;
        return this.prefix + path + this.postfix;
    }

    public boolean isRedirect(String viewName) {
        //todo#6-2 REDIRECT_PREFIX가 포함되어 있는지 체크 합니다.
        return Objects.nonNull(viewName) && viewName.toLowerCase().startsWith(REDIRECT_PREFIX);
    }

    public String getRedirectUrl(String viewName) {
        //todo#6-3 REDIRECT_PREFIX를 제외한 url을 반환 합니다.
        String url = viewName;
        if (isRedirect(viewName)) {
            url = url.substring(REDIRECT_PREFIX.length());
        }

        return url;
    }

    public String getLayOut(String viewName) {
        /*todo#6-4 viewName에
           /admin/경로가 포함되었다면 DEFAULT_ADMIN_LAYOUT 반환 합니다.
           /admin/경로가 포함되어 있지않다면 DEFAULT_SHOP_LAYOUT 반환 합니다.
        */

        // 컨트롤러가 return "/admin/product/list"; 라고 리턴했을 때 || return "admin/product/list"; 라고 리턴했을 때 모두를 대비
        // 경로의 시작이 / 인지 아닌지에 상관없이 true를 반환하도록
        if (viewName.startsWith("/admin/") || viewName.startsWith("admin/")) {
            return DEFAULT_ADMIN_LAYOUT; // 관리자 페이지
        }

        return DEFAULT_SHOP_LAYOUT; // 일반 페이지
    }
}
