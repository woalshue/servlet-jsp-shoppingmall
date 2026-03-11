package com.nhnacademy.shoppingmall.order.domain;

import java.time.LocalDateTime;

public class Order {
    public enum Status {
        CONFIRMED, SHIPPING, DELIVERED, CANCELLED
    }

    private final Integer orderId;
    private final String userId;
    private int totalPrice;
    private int pointUsed; // 이 오더로 인해 쓰게될 포인트
    private int pointEarned; // 이 오더로 인해 적립될 포인트
    private final LocalDateTime createdAt;
    private final Status status;
    private final Integer addressId; // 어떤 주소로 배송하는지 (address_id 컬럼을 FK로 추가해야 할 듯)
    // 근데 만약 유저가 나중에 주소 목록에서 주소를 수정하거나 삭제해버리면, 과거 주문 내역의 배송지 정보까지 바뀌거나 사라질 수 있음
    // 그래서 .. 주문 시점의 '주소 문자열 자체'를 orders 테이블에 복사(스냅샷) 해서 저장해야 하는게 맞지 않나?

    // 그리고 포인트 같은 경우에는, orders 테이블에서는 결과 저장 용도로 두고, point_histories 테이블에서 로그 저장하는 식으로 기록하는 방식으로 하면 될 듯
    // 언제, 왜(어떤 주문 때문에), 몇 포인트가 변동되었나? 를 히스토리에서 관리

    // 신규 주문 생성 (아직 DB에 들어가기 전이라 orderId 모름. 제외하고 객체 생성)
    public Order(String userId, int totalPrice, int pointUsed,
                 int pointEarned, LocalDateTime createdAt, Status status, Integer addressId) {
        this(null, userId, totalPrice, pointUsed, pointEarned, createdAt, status, addressId);
    }

    // 조회 시 (DB에서 이미 번호가 매겨진 주문 정보 꺼내올 때 (select) -> DB에서 준 orderId를 객체에 주입해서 초기화)
    public Order(Integer orderId, String userId, int totalPrice, int pointUsed,
                 int pointEarned, LocalDateTime createdAt, Status status, Integer addressId) {
        this.orderId = orderId;
        this.userId = userId;
        this.totalPrice = totalPrice;
        this.pointUsed = pointUsed;
        this.pointEarned = pointEarned;
        this.createdAt = createdAt;
        this.status = status;
        this.addressId = addressId;
    }
}
