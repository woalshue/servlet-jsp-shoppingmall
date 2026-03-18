package com.nhnacademy.shoppingmall.controller.mypage;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import com.nhnacademy.shoppingmall.user.exception.UserInvalidException;
import com.nhnacademy.shoppingmall.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/mypage/edit.do")
@Transactional
public class MyPageUpdateController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        UserService userService = (UserService) req.getServletContext().getAttribute(ApplicationConst.USER_SERVICE);

        // 수정 폼에 보여주기 위한 목적 (유저네임, 유저스패워드 빼고는 텍스트필드 막을거임(기존값 텍스트필드에 박아둔 채로))
        String userId = req.getParameter("userId");
        String userName = req.getParameter("userName");
        String userPassword = req.getParameter("userPassword");

        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new UserInvalidException("userId cannot be null or blank");
        }
        if (Objects.isNull(userName) || userName.isBlank()) {
            throw new UserInvalidException("userName cannot be null or blank");
        }

        userService.editUser(userId, userName, userPassword);

        User editUser = userService.getUser(userSession.getUserId());
        UserSession editUserSession = UserSession.builder()
                .userId(editUser.getUserId())
                .userName(editUser.getUserName())
                .userAuth(editUser.getUserAuth())
                .userPoint(editUser.getUserPoint())
                .build();
        session.setAttribute(SessionConst.LOGIN_USER, editUserSession);

        return "redirect:/mypage/index.do";
    }
}
