package com.nhnacademy.shoppingmall.controller.auth;

import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Controller
@RequestMapping
public class LoginController {

    @Autowired
    private UserService userService;

    @Autowired
    private PointService pointService;

    @GetMapping("/login")
    public String get(HttpServletRequest req) {

        HttpSession session = req.getSession(false);

        if (Objects.nonNull(session) && Objects.nonNull(session.getAttribute(SessionConst.LOGIN_USER))) {
            return "redirect:/index";
        }
        return "shop/login/login_form";
    }

    @PostMapping("/loginAction")
    public String post(HttpServletRequest req) {

        String userId = req.getParameter("user_id");
        String userPassword = req.getParameter("user_password");

        if (Objects.isNull(userId) || userId.isBlank() ||
                Objects.isNull(userPassword) || userPassword.isBlank()) {
            req.setAttribute("errorMessage", "Please enter your ID and password.");
            return "redirect:/login";
        }

        try {

            User user = userService.doLogin(userId, userPassword);
            // 예전 latestLoginAt을 지닌 유저 객체가 들어옴, DB에는 최신화가 되어 있으나 (userId기반) 자바 객체에서는 예전 lastestLoginAt임 ㅇㅇ

            boolean isFirstLoginToday
                    = Objects.isNull(user.getLatestLoginAt()) ||
                    !user.getLatestLoginAt().toLocalDate().equals(LocalDate.now());
            if (isFirstLoginToday) {
                // 출석용 (동기) 메서드 호출
                pointService.recordPointChange(userId, 10000, "출석 포인트", null);
            }

            User updateUser = this.userService.getUser(userId);

            HttpSession session = req.getSession(true);
            UserSession userSession = UserSession.builder()
                    .userId(updateUser.getUserId())
                    .userName(updateUser.getUserName())
                    .userAuth(updateUser.getUserAuth())
                    .userPoint(updateUser.getUserPoint())
                    .build();
            session.setAttribute(SessionConst.LOGIN_USER, userSession);

            log.debug("session loginUser: {}", session.getAttribute(SessionConst.LOGIN_USER));
            session.setMaxInactiveInterval(60 * 60);
            return "redirect:/index";

        } catch (UserNotFoundException e) {
            req.setAttribute("errorMessage", "아이디 또는 비밀번호가 잘못 되었습니다.");
            return "shop/login/login_form";
        }
    }
}
