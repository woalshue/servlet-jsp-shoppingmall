package com.nhnacademy.shoppingmall.thread.request.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.point.domain.RatePointPolicy;
import com.nhnacademy.shoppingmall.point.exception.PointInvalidException;
import com.nhnacademy.shoppingmall.point.repository.impl.PointPolicyRepositoryImpl;
import com.nhnacademy.shoppingmall.point.repository.impl.PointRepositoryImpl;
import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.point.service.impl.PointServiceImpl;
import com.nhnacademy.shoppingmall.thread.request.ChannelRequest;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;

import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * //todo#14-5 포인트 적립구현, connection은 point적립이 완료되면 반납합니다.
 *
 */

@Slf4j
public class PointChannelRequest extends ChannelRequest {

    private final String userId;
    private final int point;
    private final Integer orderId;
    private final String description;

    private final PointService pointService = new PointServiceImpl(new PointRepositoryImpl(), new UserRepositoryImpl(), new PointPolicyRepositoryImpl());

    public PointChannelRequest(String userId, int point, Integer orderId, String description) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new PointInvalidException("userId cannot be null or blank");
        }
        if (point < 0) {
            throw new PointInvalidException("point cannot be negative");
        }
        if (Objects.isNull(description) || description.isBlank()) {
            throw new PointInvalidException("description cannot be null or blank");
        }
        this.userId = userId;
        this.point = point;
        this.orderId = orderId; // orderId 없음 -> null, 없으면 회원가입
        this.description = description;
    }

    @Override
    public void execute() {
        DbConnectionThreadLocal.initialize();
        try {
            // 이미 PointService에 구현된 놈에게 처리하라고 함
            this.pointService.recordPointChange(userId, point, description, orderId);
            log.debug("Point 적립 완료: userId = {}, point = {}", userId, point);
        } catch (Exception e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error("point update error: ", e);
        } finally {
            DbConnectionThreadLocal.reset();
        }
    }
}
