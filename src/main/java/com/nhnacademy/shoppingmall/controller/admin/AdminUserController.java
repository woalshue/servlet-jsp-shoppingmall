package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Objects;

@Slf4j
@RequestMapping("/admin/user")
@Controller
public class AdminUserController {

    @Autowired
    private UserService userService;

    private final int PAGE_SIZE = 5;

    @GetMapping
    public String get(HttpServletRequest req) {

        String pgParam = req.getParameter("page");
        String rolePgParam = req.getParameter("rolePage");
        String filter = req.getParameter("filter");
        String roleFilter = req.getParameter("roleFilter");

        int pg;
        int rolePg;
        try {
            pg = Objects.isNull(pgParam) || pgParam.isBlank() ? 1 : Integer.parseInt(pgParam);
            rolePg = Objects.isNull(rolePgParam) || rolePgParam.isBlank() ? 1 : Integer.parseInt(rolePgParam);
        } catch (NumberFormatException e) {
            log.error("NumberFormatException 발생 -> page = 1로 설정합니다.");
            pg = 1;
            rolePg = 1;
        }
        if (pg <= 0) pg = 1;
        if (rolePg <= 0) rolePg = 1;

        Page<User> userPage = userService.findUsersByFilter(filter, pg, PAGE_SIZE);
        Page<User> rolePage = userService.findUsersByRole(roleFilter, rolePg, PAGE_SIZE);

        req.setAttribute("rolePage", rolePage);
        req.setAttribute("userPage", userPage);
        req.setAttribute("filter", filter);
        req.setAttribute("roleFilter", roleFilter);
        req.setAttribute("pg", pg);
        req.setAttribute("rolePg", rolePg);

        return "admin/user/users";
    }
}
