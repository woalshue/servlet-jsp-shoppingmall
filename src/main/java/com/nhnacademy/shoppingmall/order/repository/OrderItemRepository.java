package com.nhnacademy.shoppingmall.order.repository;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;

import java.util.List;

public interface OrderItemRepository {

    // 저장
    int save(OrderItem orderItem);

    // 특정 주문에 속한 모든 아이템 조회
    List<OrderItem> findAllByOrderId(int orderId);

    // 모든 주문 상세 내역 조회
    Page<OrderItem> findAllOrderItems(int page, int pageSize);
}
