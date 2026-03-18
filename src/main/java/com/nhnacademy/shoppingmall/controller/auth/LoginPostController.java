package com.nhnacademy.shoppingmall.controller.auth;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.Objects;

/**
 * //todo#13-2 로그인 구현, session은 60분동안 유지됩니다.
 *
 */
@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/loginAction.do")
@Transactional
public class LoginPostController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        UserService userService = (UserService) req.getServletContext().getAttribute(ApplicationConst.USER_SERVICE);

        String userId = req.getParameter("user_id");
        String userPassword = req.getParameter("user_password");

        if (Objects.isNull(userId) || userId.isBlank() ||
                Objects.isNull(userPassword) || userPassword.isBlank()) {
            req.setAttribute("errorMessage", "Please enter your ID and password.");
            return "redirect:/login.do";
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
            return "redirect:/index.do";
        } catch (UserNotFoundException e) {
            req.setAttribute("errorMessage", "Your ID or password is incorrect.");
            return "redirect:/login.do";
        }
    }
}
