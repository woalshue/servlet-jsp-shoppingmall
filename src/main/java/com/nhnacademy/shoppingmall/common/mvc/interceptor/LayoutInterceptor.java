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
        // 예) shop/main/index, admin/product/products 여기서부터내이리...ㅇㄹㅁㄴㄹㅁㄴ,ㄹㄴㄹㄴ
        String viewName = modelAndView.getViewName();
        if (Objects.isNull(viewName) || viewName.startsWith("redirect:")) {
            return;
        }

        String contentPath = "/WEB-INF/views/" + viewName + ".jsp";
        modelAndView.addObject("layout_content_holder", contentPath);

        if (viewName.contains("admin")) {
            modelAndView.setViewName("layout/admin");
        } else {
            modelAndView.setViewName("layout/shop");
        }
    }
}
