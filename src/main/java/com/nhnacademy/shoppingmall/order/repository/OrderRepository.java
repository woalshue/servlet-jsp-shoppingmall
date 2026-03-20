package com.nhnacademy.shoppingmall.order.repository;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;

import java.util.Optional;

public interface OrderRepository {

    // 주문 생성 (생성된 order_id 리턴)
    int save(Order order);

    // 주문 한 건 조회 (주문 상세 보기)
    Optional<Order> findByOrderIdAndUserId(int orderId, String userId);

    Optional<Order> findByOrderId(int orderId);

    // 특정 유저의 전체 주문 내역 페이징 조회 (마이페이지에서)
    Page<Order> findAllByUserId(String userId, int page, int pageSize);

    // 활성 유저의 주문만 조회
    Page<Order> findAllByActiveUser(int page, int pageSize);

    // 탈퇴 유저의 주문만 조회
    Page<Order> findAllByDeletedUser(int page, int pageSize);

    // 모든 유저의 주문 내역 페이징 조회
    Page<Order> findAllIncludingDeleteUser(int page, int pageSize);

    // 페이징 계산을 위한 전체 개수 조회
    long totalCountByUserId(String userId);

    // 주문 상태 변경 (CONOFIRMED -> CANCELLED 이런 식으로)
    int updateStatus(int orderId, Order.Status status);

    long totalCount();

    long confirmedTotalCount();

    long shippingTotalCount();

    long deliveredTotalCount();

    long cancelledTotalCount();

}
