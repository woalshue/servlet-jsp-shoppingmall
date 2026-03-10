package com.nhnacademy.shoppingmall.controller.auth;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.Objects;

@RequestMapping(method = RequestMapping.Method.POST, value = "/loginAction.do")
public class LoginPostController implements BaseController {

    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        //todo#13-2 로그인 구현, session은 60분동안 유지됩니다.

        // JSP에서 전송한 파라미터 가져옴
        String userId = req.getParameter("user_id");
        String userPassword = req.getParameter("user_password");

        // 유저 정보 조회하고 비밀번호 확인함
        User user = this.userService.doLogin(userId, userPassword);

        if (Objects.isNull(user)) {
            return "redirect:/login.do"; // 로그인 실패 -> 다시 로그인 폼으로 리다이렉트
        }

        // 로그인 성공 -> 세션 생성하고 유저 정보 담음
        HttpSession session = req.getSession(true); // 없으면 새로 생성
        session.setAttribute("user", user); // 필터들이 확인할 키 ("user")

        // 세션 60분동안 유지됨 (초 단위 설정 60분 * 60초)
        session.setMaxInactiveInterval(60 * 60);

        // 성공 후 메인 페이지로 이동
        return "shop/main/index";
    }
}
