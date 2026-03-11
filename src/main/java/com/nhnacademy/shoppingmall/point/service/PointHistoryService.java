package com.nhnacademy.shoppingmall.point.service;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;

public interface PointHistoryService {
    // 이렇게 하면 나중에 '이벤트 당첨 포인트' '리뷰 작성 포인트' 이런 거 생길 때마다 계속 인터페이스에 추가해줘야 함...
//    void saveOrderHistory(PointHistory pointHistory);
//
//    void saveWelcomeHistory(String userId);

    void savePointHistory(PointHistory pointHistory);

    Page<PointHistory> getPointHistoryList(String userId, int page);
}
