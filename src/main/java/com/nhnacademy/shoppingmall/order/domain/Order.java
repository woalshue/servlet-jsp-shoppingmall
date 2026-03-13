package com.nhnacademy.shoppingmall.order.domain;

import com.nhnacademy.shoppingmall.order.exception.OrderInvalidException;
import com.nhnacademy.shoppingmall.user.domain.User;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@ToString
@EqualsAndHashCode
public class Order {
    public enum Status {
        CONFIRMED, SHIPPING, DELIVERED, CANCELLED
    }

    private final Integer orderId;
    private final String userId;
    private final int totalPrice;
    private final int pointUsed; // 이 오더로 인해 쓰게될 포인트
    private final int pointEarned; // 이 오더로 인해 적립될 포인트
    private final LocalDateTime createdAt;
    private Status status;
    private final String deliveryAddress;
    // 그래서 .. 주문 시점의 '주소 문자열 자체'를 orders 테이블에 복사(스냅샷) 해서 저장해야 하는게 맞지 않나? -> 응 그렇게 반영함

    // 그리고 포인트 같은 경우에는, orders 테이블에서는 결과 저장 용도로 두고, point_histories 테이블에서 로그 저장하는 식으로 기록하는 방식으로 하면 될 듯
    // 언제, 왜(어떤 주문 때문에), 몇 포인트가 변동되었나? 를 히스토리에서 관리

    // 신규 주문 생성 (아직 DB에 들어가기 전이라 orderId 모름. 제외하고 객체 생성)
    public Order(String userId, int totalPrice, int pointUsed,
                 int pointEarned, LocalDateTime createdAt, String deliveryAddress) {
        this(null, userId, totalPrice, pointUsed, pointEarned, createdAt, null, deliveryAddress);
    }

    // 조회 시 혹은 updateStatus 할 때 (DB에서 이미 번호가 매겨진 주문 정보 꺼내올 때 (select) -> DB에서 준 orderId를 객체에 주입해서 초기화)
    @SuppressWarnings("java:S107")
    public Order(Integer orderId, String userId, int totalPrice, int pointUsed,
                 int pointEarned, LocalDateTime createdAt, Status status, String deliveryAddress) {
        validate(userId, totalPrice, pointUsed, pointEarned, createdAt, status, deliveryAddress);

        this.orderId = orderId;
        this.userId = userId;
        this.totalPrice = totalPrice;
        this.pointUsed = pointUsed;
        this.pointEarned = pointEarned;
        this.createdAt = createdAt;
        this.status = status;
        this.deliveryAddress = deliveryAddress;
    }

    public void setStatus(Status status) {
        if (Objects.isNull(status)) {
            throw new OrderInvalidException("status cannot be null");
        }
        this.status = status;
    }


    @SuppressWarnings("java:S107")
    private void validate(String userId, int totalPrice, int pointUsed,
                          int pointEarned, LocalDateTime createdAt, Status status, String deliveryAddress) {

        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new OrderInvalidException("userId cannot be null or blank");
        }
        if (totalPrice < 0) {
            throw new OrderInvalidException("totalPrice cannot be negative");
        }
        if (pointUsed < 0) {
            throw new OrderInvalidException("pointUsed cannot be negative");
        }
        if (pointEarned < 0) {
            throw new OrderInvalidException("pointEarned cannot be negative");
        }
        if (Objects.isNull(createdAt)) {
            throw new OrderInvalidException("createdAt cannot be null");
        }
        if (Objects.isNull(status)) {
            throw new OrderInvalidException("status cannot be null");
        }
        if (Objects.isNull(deliveryAddress) || deliveryAddress.isBlank()) {
            throw new OrderInvalidException("deliveryAddress cannot be null or blank");
        }
    }
}