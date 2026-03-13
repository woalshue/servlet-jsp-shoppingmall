package com.nhnacademy.shoppingmall.common.listener;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.point.domain.PointPolicy;
import com.nhnacademy.shoppingmall.point.domain.RatePointPolicy;
import com.nhnacademy.shoppingmall.product.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.Objects;

/**
        //todo#12 application 시작시 테스트 계정인 admin,user 등록합니다. 만약 존재하면 등록하지 않습니다.
 *
 */

@Slf4j
@WebListener
public class ApplicationListener implements ServletContextListener {

    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        sce.getServletContext().setAttribute(ApplicationConst.USER_SERVICE, userService);
        DbConnectionThreadLocal.initialize();

        try {
            if (Objects.isNull(userService.getUser("admin"))) {
                userService.saveUser(new User(
                        "admin",
                        "관리자",
                        "12345",
                        "20010101",
                        User.Auth.ROLE_ADMIN,
                        1000000,
                        LocalDateTime.now(),
                        null
                ));
                log.debug("admin 계정 등록");
            }

            if (Objects.isNull(userService.getUser("user"))) {
                userService.saveUser(new User(
                        "user",
                        "사용자",
                        "12345",
                        "20010101",
                        User.Auth.ROLE_USER,
                        1000000,
                        LocalDateTime.now(),
                        null
                ));
                log.debug("user 계정 등록");
            }
        } catch (Exception e) {
            log.error("ApplicationListener error: ", e);
        } finally {
            DbConnectionThreadLocal.reset();
        }

    }
}
