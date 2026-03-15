package com.nhnacademy.shoppingmall.common.filter;

import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Objects;

@Slf4j
@WebFilter(urlPatterns = {"/mypage/*", "/cart.do", "/cart/*", "/order.do", "/order/*"})
// 누구의 session으로 로그인 되어 있는지, point filter 하다가 나옴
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