package com.nhnacademy.shoppingmall.common.listener;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import jakarta.servlet.annotation.WebListener;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import java.time.LocalDateTime;

@Slf4j
@WebListener
public class ApplicationListener implements ServletContextListener {
    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        DbConnectionThreadLocal.initialize();

        try {
            //todo#12 application 시작시 테스트 계정인 admin,user 등록합니다. 만약 존재하면 등록하지 않습니다.
            if (this.userService.getUser("admin") == null) {
                log.debug("admin 테스트 계정 등록");
                User admin = new User("admin", "관리자", "12345", "20030219", User.Auth.ROLE_ADMIN, 1000000, LocalDateTime.now(), null);
                this.userService.saveUser(admin);
            }

            if (this.userService.getUser("user") == null) {
                log.debug("user 테스트 계정 등록");
                User user = new User("user", "사용자", "12345", "20030219", User.Auth.ROLE_USER, 1000000, LocalDateTime.now(), null);
                this.userService.saveUser(user);
            }
        } catch (Exception e) {
            log.error("초기 유저 등록 중 에러 발생 : {}", e.getMessage());
        } finally {
            DbConnectionThreadLocal.reset();
        }
    }
}
