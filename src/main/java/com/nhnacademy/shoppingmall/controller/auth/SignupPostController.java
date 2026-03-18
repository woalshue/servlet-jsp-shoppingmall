package com.nhnacademy.shoppingmall.controller.auth;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.point.exception.PointException;
import com.nhnacademy.shoppingmall.thread.channel.RequestChannel;
import com.nhnacademy.shoppingmall.thread.request.impl.PointChannelRequest;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.time.LocalDateTime;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/signupAction.do")
@Transactional
public class SignupPostController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        UserService userService = (UserService) req.getServletContext().getAttribute(ApplicationConst.USER_SERVICE);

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

        RequestChannel requestChannel = (RequestChannel) req.getServletContext().getAttribute(ApplicationConst.REQUEST_CHANNEL);

        try {
            // 회원가입 시 포인트 적립이므로 orderId 필드는 널로 처리
            requestChannel.addRequest(new PointChannelRequest(userId, 1_000_000, null, "회원가입 포인트 적립"));
            // todo pointHistory 저장 로직 추가
        } catch (InterruptedException e) {
            log.error("회원가입 포인트 요청 중 실패 : {}", e.getMessage());
            Thread.currentThread().interrupt();
            throw new PointException("Error is occurred by earning init point(1_000_000):", e);
        }

        return "redirect:/login.do";
    }

}