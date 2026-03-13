package com.nhnacademy.shoppingmall.point.repository;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;

public interface PointRepository {
    int save(PointHistory pointHistory);

    long totalCount(String userId); //

    Page<PointHistory> getPointHistoryList(String userId, int page, int pageSize);
    // todo: 적립 및 사용내역 분리list 필터
}