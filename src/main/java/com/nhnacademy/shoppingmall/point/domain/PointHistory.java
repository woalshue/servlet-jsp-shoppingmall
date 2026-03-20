package com.nhnacademy.shoppingmall.point.domain;

import com.nhnacademy.shoppingmall.point.exception.PointInvalidException;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @param pointHistoryId
 * @param createdAt
 */

public record PointHistory(long pointHistoryId,
                           String userId,
                           Integer orderId,
                           int point,
                           String description,
                           LocalDateTime createdAt) {
    // 주문 시 적립
    public static PointHistory creatingOrder(String userId, Integer orderId, int point, String description) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new PointInvalidException("userId cannot be null OR blank");
        }
        if (Objects.isNull(orderId) || orderId <= 0) {
            throw new PointInvalidException("orderId cannot be negative or zero or null");
        }
        if (point < 0) {
            throw new PointInvalidException("point cannot be negative");
        }
        if (Objects.isNull(description) || description.isBlank()) {
            throw new PointInvalidException("description cannot be null or blank");
        }
        return new PointHistory(userId, orderId, point, description);
    }

    // 일반 적립 (최초 웰컴 적립 혹은 그냥 막 퍼주고 싶을 때.. 뭐 그럴 때 뭔지 알지?)
    public static PointHistory creatingPoint(String userId, int point, String description) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new PointInvalidException("userId cannot be null OR blank");
        }
        if (point < 0) {
            throw new PointInvalidException("orderId cannot be negative");
        }
        if (Objects.isNull(description) || description.isBlank()) {
            throw new PointInvalidException("description cannot be null or blank");
        }

        return new PointHistory(userId, null, point, description);
    }

    public PointHistory(String userId, Integer orderId, int point, String description) {
        this(0, userId, orderId, point, description, LocalDateTime.now());
    }
    public long getPointHistoryId() {
        return pointHistoryId;
    }
    public String getUserId() {
        return userId;
    }
    public Integer getOrderId() {
        return orderId;
    }
    public int getPoint() {
        return point;
    }
    public String getDescription() {
        return description;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
