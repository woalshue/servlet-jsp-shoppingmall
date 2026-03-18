package com.nhnacademy.shoppingmall.controller.admin.user;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = "/admin/user.do")
@Transactional
public class AdminUserController implements BaseController {
    private final int PAGE_SIZE = 5;

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        UserService userService = (UserService) req.getServletContext().getAttribute(ApplicationConst.USER_SERVICE);

        String pageParam = req.getParameter("page");
        String filter = req.getParameter("filter");

        int page;
        try {
            page = Objects.isNull(pageParam) || pageParam.isBlank() ? 1 : Integer.parseInt(pageParam);
        } catch (NumberFormatException e) {
            log.error("NumberFormatException 발생 -> page = 1로 설정합니다.");
            page = 1;
        }

        // TODO (재민) filter를 JSP에서 쿼리스트링에 ?filter=active 이런 식으로 붙여서 줄 것임. 이거 꺼내서 쓰는 구조로 함
        Page<User> userPage;
        if ("active".equals(filter)) {
            userPage = userService.findAllUsersActive(page, PAGE_SIZE);

        } else if("deleted".equals(filter)) {
            userPage = userService.findAllUsersDeleted(page, PAGE_SIZE);

        } else {
            userPage = userService.findAllUsers(page, PAGE_SIZE);
        }

        req.setAttribute("userPage", userPage);
        req.setAttribute("filter", filter);

        return "admin/user/users";
    }
}
