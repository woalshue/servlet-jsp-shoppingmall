package com.nhnacademy.shoppingmall.common.filter;

import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

/**
        //todo#10 /mypage/ 하위경로의 접근은 로그인한 사용자만 접근할 수 있습니다.
 *
 */

@Slf4j
@WebFilter(urlPatterns = "/mypage/*")
public class LoginCheckFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {

        String requestURI = req.getRequestURI();
        log.debug("requestURI: {}", requestURI);

        HttpSession session = req.getSession(false); // 기존 세션을 가져오되 없으면 새로 만들지 않음

        if (Objects.isNull(session) || Objects.isNull(session.getAttribute(SessionConst.LOGIN_USER))) {
            res.sendRedirect(req.getContextPath() + "/login.do");
            return;
        }
        chain.doFilter(req, res);
    }
}