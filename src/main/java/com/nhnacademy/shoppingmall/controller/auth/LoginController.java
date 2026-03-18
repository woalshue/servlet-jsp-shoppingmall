package com.nhnacademy.shoppingmall.controller.auth;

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

import java.util.Objects;

@Slf4j
@Controller
@RequestMapping
public class LoginController {

    @Autowired
    private UserService userService;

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
            HttpSession session = req.getSession(true);
            UserSession userSession = UserSession.builder()
                    .userId(user.getUserId())
                    .userName(user.getUserName())
                    .userAuth(user.getUserAuth())
                    .userPoint(user.getUserPoint())
                    .build();
            session.setAttribute(SessionConst.LOGIN_USER, userSession);
            log.debug("session loginUser: {}", session.getAttribute(SessionConst.LOGIN_USER));
            session.setMaxInactiveInterval(60 * 60);
            return "redirect:/index";

        } catch (UserNotFoundException e) {
            req.setAttribute("errorMessage", "Your ID or password is incorrect.");
            return "redirect:/login/login_form";
        }
    }
}
