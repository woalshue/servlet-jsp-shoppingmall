package com.nhnacademy.shoppingmall.order.service;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;

import java.util.List;

public interface OrderService {

    // '어떤 상품을 샀는지' 까지 포함
    int saveOrder(String userId, String deliveryAddress, List<OrderItem> items);

    int updateStatus(int orderId, Order.Status status);

    // 주문 한건
    Order getOrder(int orderId, String userId);

    Order getOrder(int orderId);

    // 한 유저의 주문 - myPage
    Page<Order> getMyOrders(String userId, int page, int pageSize);

    // 모든 주문 list - 관리자
    Page<Order> getTotalOrders(int page, int pageSize);

    // is_deleted: 0 (활성 상태인 유저)
    Page<Order> getActiveUserOrders(int page, int pageSize);

    // is_deleted: 1 (회원 탈퇴한 유저)
    Page<Order> getDeletedUserOrders(int page, int pageSize);

    List<OrderItem> getOrderItems(int orderId, String userId);

    long totalCount();

    long confirmedTotalCount();

    long shippingTotalCount();

    long deliveredTotalCount();

    long cancelledTotalCount();

    void cancelOrder(int orderId, String userId);

    int placeOrder(String userId, String deliveryAddress);

}