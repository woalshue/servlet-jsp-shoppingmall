package com.nhnacademy.shoppingmall.common.mvc.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Objects;

// TODO 그냥 복붙함 나중에 보자
// 기존 ViewResolver에서 content layout holder 잡아주던 거 대신 해 주는 역할
public class LayoutInterceptor implements HandlerInterceptor {

    // HandlerInterceptor의 postHandle 메서드는 컨트롤러가 실행된 후, 뷰가 렌더링되기 전에 실행됨

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {
        if (Objects.isNull(modelAndView)) {
            return;
        }

        // 컨트롤러가 리턴한 viewName 가져옴
        // 예) shop/main/index, admin/product/products
        String viewName = modelAndView.getViewName();

        // 가져온 viewName이 널이거나, 리다이렉트면 -> 레이아웃 필요없으니 그냥 통과
        if (Objects.isNull(viewName) || viewName.startsWith("redirect:")) {
            return;
        }

        // layout_content_holder = "/WEB-INF/views/shop/main/index.jsp 이런식으로 됨
        // shop.jsp에서 <jsp:include page="${layout_content_holder}"/> 로 이 경로를 인클루드함
        String contentPath = "/WEB-INF/views/" + viewName + ".jsp";
        modelAndView.addObject("layout_content_holder", contentPath);

        // 컨트롤러가 shop/main/index 반환했지만, 실제로는 layout/shop = shop.jsp가 렌더링되고,
        // shop.jsp 안에서 layout_content_holder로 index.jsp를 인클루드 하는 구조
        if (viewName.contains("admin")) {
            modelAndView.setViewName("layout/admin"); // admin.jsp로 감싸기
        } else {
            modelAndView.setViewName("layout/shop"); // shop.jsp로 감싸기
        }
    }
}
