package com.nhnacademy.shoppingmall.order.repository.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.OrderItemTableException;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Repository
public class OrderItemRepositoryImpl implements OrderItemRepository {

    @Autowired
    private DataSource dataSource;

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    @Override
    public int save(OrderItem orderItem) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "insert into order_items (product_id, order_id, quantity, price) values (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, orderItem.getProductId());
            ps.setInt(2, orderItem.getOrderId());
            ps.setInt(3, orderItem.getQuantity());
            ps.setInt(4, orderItem.getPrice());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderItemTableException("Error is occurred by save orderItem: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return 0;
    }

    @Override
    public List<OrderItem> findAllByOrderId(int orderId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from order_items where order_id = ? order by order_item_id asc";

        List<OrderItem> orderItems = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orderItems.add(mapToOrderItem(rs));
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderItemTableException("Error is occurred by finding All by order_id: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return orderItems;
    }

    // 모든 주문 상세 내역 조회
    @Override
    public Page<OrderItem> findAllOrderItems(int page, int pageSize) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from order_items order by order_id desc, order_item_id asc limit ? offset ?";

        String countSql = "select count(*) from order_items";

        List<OrderItem> orderItems = new ArrayList<>();
        long totalCount = 0;

        try {
            try (PreparedStatement psCount = connection.prepareStatement(countSql);
                 ResultSet rsCount = psCount.executeQuery()) {
                if (rsCount.next()) {
                    totalCount = rsCount.getLong(1);
                }
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int offset = (page - 1) * pageSize;

                ps.setInt(1, pageSize);
                ps.setInt(2, offset);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orderItems.add(mapToOrderItem(rs));
                    }
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT + "(count query error)", countSql, e.getMessage());
            log.error(SQL_LOG_FORMAT + "(select * query error)", sql, e.getMessage());

            throw new OrderItemTableException("Error is occurred by find all order items: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(orderItems, totalCount, page, pageSize);
    }

    private OrderItem mapToOrderItem(ResultSet rs) throws SQLException {
        return new OrderItem(
                rs.getInt("order_item_id"),
                rs.getInt("product_id"),
                rs.getInt("order_id"),
                rs.getInt("quantity"),
                rs.getInt("price")
        );
    }
}
