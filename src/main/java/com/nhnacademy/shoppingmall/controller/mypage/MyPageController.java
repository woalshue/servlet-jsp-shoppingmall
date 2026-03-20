package com.nhnacademy.shoppingmall.controller.mypage;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.exception.OrderInvalidException;
import com.nhnacademy.shoppingmall.order.exception.OrderNotFoundException;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import com.nhnacademy.shoppingmall.user.exception.UserInvalidException;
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
@RequestMapping("/mypage")
@Controller
public class MyPageController {

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private PointService pointService;

    private final int PAGE_SIZE = 5;

    @GetMapping("/index")
    public String get(HttpServletRequest req) {

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new UserInvalidException("userId cannot be null or blank");
        }

        User user = userService.getUser(userId);

        // JSP에서 쓸라고
        req.setAttribute("user", user);

        return "shop/mypage/index";
    }

    @GetMapping("/edit")
    public String edit(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new UserInvalidException("userId cannot be null or blank");
        }

        User user = userService.getUser(userId);

        req.setAttribute("user", user);

        return "shop/mypage/edit";
    }

    @PostMapping("/edit")
    public String update(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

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

        return "redirect:/mypage/index";
    }

    @PostMapping("/delete")
    public String delete(HttpServletRequest req) {
        // 회원 탈퇴

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new UserInvalidException("userId cannot be null or blank");
        }

        userService.deleteUser(userId); // 삭제

        session.invalidate(); // 세션 무효화

        return "redirect:/login";
    }

    @GetMapping("/orders")
    public String order(HttpServletRequest req) {
        // 페이징 처리 해야 함

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new UserInvalidException("userId cannot be null or blank");
        }

        String pageParam = req.getParameter("page");

        int page;
        try {
            page = Objects.isNull(pageParam) || pageParam.isBlank() ? 1 : Integer.parseInt(pageParam);
        } catch (NumberFormatException e) {
            log.error("NumberFormatException 발생 -> page = 1로 설정합니다");
            page = 1;
        }

        Page<Order> orderPage = orderService.getMyOrders(userId, page, PAGE_SIZE);

        req.setAttribute("orderPage", orderPage);

        return "shop/mypage/orders";
    }

    // 주문 취소
    @PostMapping("/cancel")
    public String orderCancel(HttpServletRequest req) {

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new UserInvalidException("userId cannot be null or blank");
        }

        String orderIdParam = req.getParameter("orderId");
        if (Objects.isNull(orderIdParam) || orderIdParam.isBlank()) {
            throw new OrderInvalidException("orderId cannot be null or blank");
        }
        int orderId;
        try {
            orderId = Integer.parseInt(orderIdParam);
        } catch (NumberFormatException e) {
            log.error("NumberFormatException 발생 -> orderId parse 과정에서 발생");
            throw new OrderInvalidException("error while parsing orderIdParam to int");
        }

        this.orderService.cancelOrder(orderId, userId);

        return "redirect:/mypage/orders";

    }

    @GetMapping("/point")
    public String point(HttpServletRequest req) {

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String userId = userSession.getUserId();
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new UserInvalidException("userId cannot be null or blank");
        }

        String pageParam = req.getParameter("page");

        int page;
        try {
            page = Objects.isNull(pageParam) || pageParam.isBlank() ? 1 : Integer.parseInt(pageParam);
        } catch (NumberFormatException e) {
            log.error("NumberFormatException 발생 -> page = 1로 설정합니다");
            page = 1;
        }
        if (page <= 0) page = 1;

        Page<PointHistory> pointHistoryPage = pointService.getPointHistoryList(userId, page, PAGE_SIZE);
        req.setAttribute("pointHistoryPage", pointHistoryPage);
        return "shop/mypage/point";
    }
}
