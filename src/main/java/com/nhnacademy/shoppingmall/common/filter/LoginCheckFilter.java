package com.nhnacademy.shoppingmall.common.filter;

import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Objects;

@Slf4j
@WebFilter(
        filterName = "loginCheckFilter",
        urlPatterns = "/mypage/*" // /mypage/로 시작하는 모든 요청 잡아냄
)
public class LoginCheckFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        //todo#10 /mypage/ 하위경로의 접근은 로그인한 사용자만 접근할 수 있습니다.

        // 세션 가져옴 (없으면 널 리턴. false니까. 로그인 안 한 사람에게 새 세션 만들어줄 필요 없으니까)
        HttpSession session = req.getSession(false);

        // 세션이 없거나, 세션은 있지만 "user"라는 이름의 로그인 정보가 담겨있지 않으면 로그인 안 한 상태
        if (Objects.isNull(session) || Objects.isNull(session.getAttribute("user"))) { // TODO 재민 로그인 쪽에서 함 봐야 할듯 어떻게 담는지
            log.debug("로그인하지 않은 사용자: /login.do로 리다이렉트 ");

            res.sendRedirect("/login.do");
            return; // 뒷쪽 실행X 종료
        }

        chain.doFilter(req, res); // 로그인 한 사용자라면 다음 필터나 서블릿으로 넘김
    }
}