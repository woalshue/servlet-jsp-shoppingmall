package com.nhnacademy.shoppingmall.thread.request.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.exception.PointInvalidException;
import com.nhnacademy.shoppingmall.point.repository.impl.PointHistoryRepositoryImpl;
import com.nhnacademy.shoppingmall.point.service.PointHistoryService;
import com.nhnacademy.shoppingmall.point.service.impl.PointHistoryServiceImpl;
import com.nhnacademy.shoppingmall.thread.request.ChannelRequest;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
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

    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());
    private final PointHistoryService pointHistoryService = new PointHistoryServiceImpl(new PointHistoryRepositoryImpl());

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
            // 포인트 업데이트 실행
            this.userService.updatePoint(userId, point);

            // 2. [추가 제언] 포인트 이력 저장 (회원가입 축하 포인트)
            // pointHistoryService.saveHistory(new PointHistory(userId, point, "회원가입 축하", ...));

            PointHistory pointHistory;

            if (Objects.nonNull(this.orderId)) {
                pointHistory = PointHistory.creatingOrder(userId, orderId, point, description);
            } else {
                pointHistory = PointHistory.creatingPoint(userId, point, description);
            }

            this.pointHistoryService.savePointHistory(pointHistory);

            log.debug("Point 적립 및 이력 저장 완료: {}", pointHistory);

            log.debug("pointChannel execute - userId: {}, point: {}", userId, point);
        } catch (Exception e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error("point update error: ", e);
        } finally {
            DbConnectionThreadLocal.reset();
        }
    }
}
