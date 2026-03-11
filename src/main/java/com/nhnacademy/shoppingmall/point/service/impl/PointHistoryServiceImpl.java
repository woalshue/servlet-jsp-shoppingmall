package com.nhnacademy.shoppingmall.point.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.exception.PointInvalidException;
import com.nhnacademy.shoppingmall.point.repository.PointHistoryRepository;
import com.nhnacademy.shoppingmall.point.service.PointHistoryService;

import java.util.Objects;

public class PointHistoryServiceImpl implements PointHistoryService {

    private final PointHistoryRepository pointHistoryRepository;

    public PointHistoryServiceImpl(PointHistoryRepository pointHistoryRepository) {
        this.pointHistoryRepository = Objects.requireNonNull(pointHistoryRepository, "pointHistory cannot be null");
    }

    @Override
    public void savePointHistory(PointHistory pointHistory) {
        if (Objects.isNull(pointHistory)) {
            throw new PointInvalidException("pointHistory cannot be null");
        }
        pointHistoryRepository.save(pointHistory);
    }

    @Override
    public Page<PointHistory> getPointHistoryList(String userId, int page) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new PointInvalidException("userId cannot be null or blank");
        }
        if (page < 0) {
            throw new PointInvalidException("page cannot be negative");
        }
        return pointHistoryRepository.getPointHistoryList(userId, page);
    }
}
