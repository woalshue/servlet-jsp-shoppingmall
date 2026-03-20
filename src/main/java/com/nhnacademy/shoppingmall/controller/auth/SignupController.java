package com.nhnacademy.shoppingmall.controller.auth;

import com.nhnacademy.shoppingmall.point.exception.PointException;
import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.exception.UserInvalidException;
import com.nhnacademy.shoppingmall.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Controller
@RequestMapping
public class SignupController {

    @Autowired
    private UserService userService;

    @Autowired
    private PointService pointService;

    @GetMapping("/signup")
    public String get() {
        return "shop/signup/signup_form";
    }

    @PostMapping("/signupAction")
    public String post(HttpServletRequest req) {

        String userId = req.getParameter("user_id");
        String userName = req.getParameter("user_name");
        String password = req.getParameter("user_password");
        String userBirth = req.getParameter("user_birth");

        if(Objects.isNull(userId) || userId.isBlank() ||
                Objects.isNull(userName) || userName.isBlank() ||
                Objects.isNull(password) || password.isBlank() ||
                Objects.isNull(userBirth) || userBirth.isBlank()) {

            return "redirect:/signup?error=invalid";
        }

        User user = new User(
                userId,
                userName,
                password,
                userBirth,
                User.Auth.ROLE_USER,
                0,
                LocalDateTime.now(),
                null,
                false);

        if (Objects.nonNull(userService.getUser(userId))) {
            return "redirect:/signup?error=duplicate";
        }

        userService.saveUser(user);

        // 내부적으로 @Async라서 예외가 호출한 스레드로 전파 안 됨 -> try-catch로 감쌀 필요 없음
        pointService.recordPointChangeAsync(userId, 1000000, "회원가입 축하 포인트 적립", null);

        return "redirect:/login";
    }
}
