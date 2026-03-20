package com.nhnacademy.shoppingmall.point.service;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;

public interface PointService {

    // 주문 외에 회원가입 적립 위한 메서드 (PointChannelRequest에서 이거 호출)
    void recordPointChangeAsync(String userId, int amount, String description, Integer orderId);

    void recordPointChange(String userId, int amount, String description, Integer orderId);

    void deductPoint(String userId, int orderId, int point, String description);

    void earnPoint(String userId, int orderId, int point, String description);

    Page<PointHistory> getPointHistoryList(String userId, int page, int pageSize);

    int calculate(int totalPrice);

    void updatePolicy(double rate);

}
