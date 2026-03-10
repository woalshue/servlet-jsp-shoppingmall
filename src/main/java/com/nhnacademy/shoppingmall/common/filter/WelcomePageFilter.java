package com.nhnacademy.shoppingmall.common.filter;

import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// 사용자가 주소창에 http://localhost:8080/ 처럼 아무 경로 없이 접속했을 때 웰컴페이지로 연결해줌
@Slf4j
@WebFilter(
        filterName = "welcomPageFilter",
        urlPatterns = "/" // 루트 경로(/)로 들어오는 요청만 잡음 (모든 경로 /* 아님)
)
public class WelcomePageFilter extends HttpFilter {
    // HttpFilter를 상속받음 (원래 필터 만들때 Filter 인터페이스 구현했었음)
    // HttpFilter는 내부적으로 이미 ServletRequest를 HttpServletRequest로 캐스팅 해 뒀으므로, 직접 타입 바꿀 필요 없이 HTTP 메서드 바로 쓸 수 있음

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        //todo#9 /요청이 오면 welcome page인 index.do redirect 합니다.

        // 사용자가 요청한 전체 주소(URI) 가져옴
        // http://loclahost:8080/ 으로 접속했으면 / 가 저장됨
        String requestUri = req.getRequestURI();
        log.debug("requestUri: {}", requestUri);

        // 요청주소가 딱 / 이거나, 플젝 이름이 포함된 루트 경로(ContextPath + /)일때만
        if (requestUri.equals("/") || requestUri.equals(req.getContextPath() + "/")) {
            log.debug("redirect to /index.do");
            res.sendRedirect("/index.do");
            return; // 리다이렉트 후 필터 체인 중단
            // 리다이렉트 명령 내렸으면 뒷쪽의 코드 실행하거나 다음 필터로 넘기면 안 되기 때문에 여기서 종료
        }

        // /index.do 이런 식으로 구체적인 주소로 들어왔으면 if문 안 타고 여기로
        chain.doFilter(req, res); // 다음 필터나 서블릿에게 넘김
    }
}
