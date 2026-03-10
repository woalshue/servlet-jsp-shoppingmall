package com.nhnacademy.shoppingmall.controller.auth;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.Objects;

@RequestMapping(method = RequestMapping.Method.GET, value = "/logout.do")
public class LogoutController implements BaseController {
    //todo#13-3 로그아웃 구현

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        // 기존 세션 있는지 확인 (없으면 안 만듬 널 던짐)
        HttpSession session = req.getSession(false);

        // 세션이 존재한다면 무효화시킴
        // 로그아웃은 세션이 존재할 때 세션 자체를 날리는것이 목적임 그니까 세션 존재 여부만 체크
        if (Objects.nonNull(session)) {
            session.invalidate();
        }

        // 로그아웃 후에는 로그인페이지(웰컴페이지)로 리다이렉트
        return "redirect:/index.do";
    }
}
