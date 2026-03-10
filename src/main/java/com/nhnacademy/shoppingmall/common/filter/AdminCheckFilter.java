package com.nhnacademy.shoppingmall.common.filter;

import com.nhnacademy.shoppingmall.user.domain.User;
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
        filterName = "adminCheckFilter",
        urlPatterns = "/admin/*" // /admin/ 으로 시작하는 모든 요청 잡아냄
)
public class AdminCheckFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        //todo#11 /admin/ 하위 요청은 관리자 권한의 사용자만 접근할 수 있습니다. ROLE_USER가 접근하면 403 Forbidden 에러처리

        // 세션 가져옴 (없으면 널 리턴)
        HttpSession session = req.getSession(false);

        // 로그인할 때 세션에 넣어두기로 한 user라는 이름의 객체 꺼냄
        User user = (session != null) ? (User) session.getAttribute("user") : null; // TODO 재민 로그인 쪽에서 함 봐야할듯

        // 세션에서 꺼낸 user가 널이면 -> 로그인조차 안 한 놈
        if (Objects.isNull(user)) {
            log.warn("Unauthorized access attemp to /admin");
            res.sendRedirect("/login.do"); // 로그인 페이지로 리다이렉트
            return; // 종료
        }

        // 로그인은 했지만, 권한이 어드민이 아니라면,
        if (user.getUserAuth() != User.Auth.ROLE_ADMIN) {
            log.warn("Forbidden access: user {} tried to access admin page", user.getUserId());

            res.sendError(403, "관리자만 접근 가능합니다"); // 403 응답 에러 처리
            return; // 종료
        }

        // 여기까지 온다면 관리자니까 통과
        chain.doFilter(req, res); // 다음으로 넘김
    }
}
