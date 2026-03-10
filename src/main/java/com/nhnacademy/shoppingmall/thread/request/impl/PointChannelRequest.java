package com.nhnacademy.shoppingmall.thread.request.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.thread.request.ChannelRequest;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

import java.util.Objects;

/**
//todo#14-5 포인트 적립구현, connection은 point적립이 완료되면 반납합니다.
 *
 */

@Slf4j
public class PointChannelRequest extends ChannelRequest {

    private final String userId;
    private final int point;
    private final UserRepository userRepository;

    public PointChannelRequest(String userId, int point, UserRepository userRepository) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new IllegalArgumentException("userId cannot be null or blank");
        }
        if (point < 0) {
            throw new IllegalArgumentException("point cannot be negative");
        }
        if (Objects.isNull(userRepository)) {
            throw new IllegalArgumentException("userRepository cannot be null");
        }
        this.userId = userId;
        this.point = point;
        this.userRepository = userRepository;
    }

    @Override
    public void execute() {
        DbConnectionThreadLocal.initialize();
        try {
            log.debug("pointChannel execute - userId: {}, point: {}", userId, point);
            userRepository.updateUserPoint(userId, point);
        } catch (Exception e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error("point update error: ", e);
        } finally {
            DbConnectionThreadLocal.reset();
        }
    }
}
