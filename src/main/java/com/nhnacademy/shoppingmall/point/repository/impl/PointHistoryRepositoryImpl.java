package com.nhnacademy.shoppingmall.point.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.exception.PointException;
import com.nhnacademy.shoppingmall.point.repository.PointHistoryRepository;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class PointHistoryRepositoryImpl implements PointHistoryRepository {

    private static final int PAGESIZE = 10;

    @Override
    public int save(PointHistory pointHistory) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "insert into point_histories (user_id, order_id, point, description, created_at) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement psmt = connection.prepareStatement(sql);) { // 저장 직후 자바 객체에 아이디 즉시 채워주기 위해
            psmt.setString(1, pointHistory.userId());
            psmt.setObject(2, pointHistory.orderId()); // 널일수도 있음 (적립이면)
            psmt.setInt(3, pointHistory.point());
            psmt.setString(4, pointHistory.description());
            psmt.setTimestamp(5, Timestamp.valueOf(pointHistory.createdAt()));

            return psmt.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error("sql: {}, error: {}", sql, e.getMessage());
            throw new PointException("Error is occurred by saving point history: ", e);
        }
    }

    @Override
    public long totalCount(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select count(*) from point_histories where user_id = ?";

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setString(1, userId);

            try (ResultSet rs = psmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error("sql: {}, error: {}", sql, e.getMessage());
            throw new PointException("Error is occurred by counting point history with user id: {}", e);
        }

        return 0l;
    }

    @Override
    public Page<PointHistory> getPointHistoryList(String userId, int page) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select * from point_histories where user_id = ? order by created_at desc limit ?, ?"; // 최신 이력 위로 오도록 정렬

        List<PointHistory> pointHistories = new ArrayList<>();
        long totalCount = totalCount(userId);

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            // 오프셋 계산: (현재페이지 - 1) * 페이지당 로우 수
            int offset = (page - 1) * PAGESIZE;

            psmt.setString(1, userId);
            psmt.setInt(2, offset);
            psmt.setInt(3, PAGESIZE);

            try (ResultSet rs = psmt.executeQuery()) {
                while (rs.next()) {
                    PointHistory pointHistory = new PointHistory(
                            rs.getLong("point_history_id"),
                            rs.getString("user_id"),
                            (Integer) rs.getObject("order_id"), // 널 체크 가능한 getObject 사용
                            rs.getInt("point"),
                            rs.getString("description"),
                            rs.getTimestamp("created_at").toLocalDateTime()
                    );

                    pointHistories.add(pointHistory);
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error("sql: {}, error: {}", sql, e.getMessage());
            throw new PointException("Error is occurred by listing point history: ", e);
        }

        // Page 객체에 담아서 리턴 (리스트, 전체 개수)
        return new Page<>(pointHistories, totalCount);
    }
}