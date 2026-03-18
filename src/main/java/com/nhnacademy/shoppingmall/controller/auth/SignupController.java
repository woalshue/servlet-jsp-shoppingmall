package com.nhnacademy.shoppingmall.controller.auth;

import com.nhnacademy.shoppingmall.point.exception.PointException;
import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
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

        userService.saveUser(user);


        try {
            pointService.recordPointChange(userId,  1000000, "회원가입 축하 포인트 적립", null);
        } catch (Exception e) {
            log.error("회원가입 포인트 요청 중 실패 : {}", e.getMessage());
            throw new PointException("Error is occurred by earning init point(1_000_000):", e);
        }

        return "redirect:/login";
    }
}
