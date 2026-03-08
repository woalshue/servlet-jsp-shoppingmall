package com.nhnacademy.shoppingmall.common.filter;

import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 //todo#9 /요청이 오면 welcome page인 index.do redirect 합니다.*
 */

@Slf4j
@WebFilter(urlPatterns = "/")
public class WelcomePageFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        String requestURI = req.getRequestURI();
        log.debug("requestURI: {}", requestURI);

        if (requestURI.equals("/") || requestURI.equals(req.getContextPath() + "/")) {
            res.sendRedirect(req.getContextPath() + "/index.do");
            return;
        }
        chain.doFilter(req, res);

    }
}
