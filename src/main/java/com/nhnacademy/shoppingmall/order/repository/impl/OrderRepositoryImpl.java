package com.nhnacademy.shoppingmall.order.repository.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.exception.OrderTableException;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.tags.shaded.org.apache.xpath.operations.Or;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
public class OrderRepositoryImpl implements OrderRepository {

    @Autowired
    private DataSource dataSource;

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    // 주문 생성 (생성된 order_id 리턴)
    @Override
    public int save(Order order) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "insert into orders (user_id, total_price, point_used, point_earned, created_at, delivery_address) values (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getUserId());
            ps.setInt(2, order.getTotalPrice());
            ps.setInt(3, order.getPointUsed());
            ps.setInt(4, order.getPointEarned());
            ps.setTimestamp(5, Timestamp.valueOf(order.getCreatedAt()));
            ps.setString(6, order.getDeliveryAddress());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by save order: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return 0;
    }

    // 주문 한 건 조회 (주문 상세 보기)
    @Override
    public Optional<Order> findByOrderIdAndUserId(int orderId, String userId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from orders where order_id = ? AND user_id = ? order by created_at desc";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setString(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapToOrder(rs));
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by finding Order by order_id and userId: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Order> findByOrderId(int orderId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from orders where order_id = ?";

        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, orderId);

            log.debug("orderId: {}", orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return Optional.of(mapToOrder(rs));
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by finding Order by orderId: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return Optional.empty();
    }

    // 활성 유저의 주문만 조회
    @Override
    public Page<Order> findAllByActiveUser(int page, int pageSize) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select o.*" +
                "from orders o " +
                "join users u on o.user_id = u.user_id " +
                "where u.is_deleted = 0 " +
                "order by o.created_at desc limit ? offset ?";

        String countSql = "select count(*) from orders o join users u on o.user_id = u.user_id where u.is_deleted = 0";

        List<Order> orders = new ArrayList<>();
        long totalCount = 0;

        try {
            try (PreparedStatement psCount = connection.prepareStatement(countSql);
                 ResultSet rsCount = psCount.executeQuery();) {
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
                        orders.add(mapToOrder(rs));
                    }
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by finding all order where active user's: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(orders, totalCount, page, pageSize);
    }

    // 탈퇴 유저의 주문만 조회
    @Override
    public Page<Order> findAllByDeletedUser(int page, int pageSize) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select o.*" +
                "from orders o " +
                "join users u on o.user_id = u.user_id " +
                "where u.is_deleted = 1 " +
                "order by o.created_at desc limit ? offset ?";

        String countSql = "select count(*) from orders o join users u on o.user_id = u.user_id where u.is_deleted = 1";

        List<Order> orders = new ArrayList<>();
        long totalCount = 0;

        try {
            try (PreparedStatement psCount = connection.prepareStatement(countSql);
                 ResultSet rsCount = psCount.executeQuery()) {
                if (rsCount.next()) totalCount = rsCount.getLong(1);
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int offset = (page - 1) * pageSize;
                ps.setInt(1, pageSize);
                ps.setInt(2, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orders.add(mapToOrder(rs));
                    }
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by finding all order where deleted users's: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(orders, totalCount, page, pageSize);
    }

    // 페이징 계산을 위한 전체 개수 조회
    @Override
    public long totalCountByUserId(String userId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select count(*) from orders where user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by counting total by user_id: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return 0l;
    }

    // 특정 유저의 전체 주문 내역 페이징 조회 (마이페이지에서)
    @Override
    public Page<Order> findAllByUserId(String userId, int page, int pageSize) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from orders where user_id = ? order by created_at desc limit ? offset ?";

        List<Order> orders = new ArrayList<>();
        long totalCount = totalCountByUserId(userId);

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int offset = (page - 1) * pageSize;

            ps.setString(1, userId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapToOrder(rs));
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by finding Orders by user_id", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(orders, totalCount, page, pageSize);
    }

    // 페이징 계산을 위한 전체 개수 조회
    @Override
    public long totalCount() {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select count(*) from orders";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by counting total", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return 0l;
    }

    // 모든 유저의 주문 내역 페이징 조회
    @Override
    public Page<Order> findAllIncludingDeleteUser(int page, int pageSize) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from orders order by created_at desc limit ? offset ?";

        List<Order> orders = new ArrayList<>();
        long totalCount = totalCount();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int offset = (page - 1) * pageSize;

            ps.setInt(1, pageSize);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapToOrder(rs));
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by finding All Orders", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(orders, totalCount, page, pageSize);
    }

    // 주문 상태 변경 (CONOFIRMED -> CANCELLED 이런 식으로)
    @Override
    public int updateStatus(int orderId, Order.Status status) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update orders set status = ? where order_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            return ps.executeUpdate();

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by update order status: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    private Order mapToOrder(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("order_id"),
                rs.getString("user_id"),
                rs.getInt("total_price"),
                rs.getInt("point_used"),
                rs.getInt("point_earned"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                Order.Status.valueOf(rs.getString("status")),
                rs.getString("delivery_address")
        );
    }

    @Override
    public long confirmedTotalCount() {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select count(*) from orders where status = 'CONFIRMED'";

        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by confirmedTotalCount: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return 0l;

    }

    @Override
    public long shippingTotalCount() {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select count(*) from orders where status = 'SHIPPING'";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by shippingTotalCount: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return 0l;
    }

    @Override
    public long deliveredTotalCount() {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select count(*) from orders where status = 'DELIVERED'";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by deliveredTotalCount: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return 0l;
    }

    @Override
    public long cancelledTotalCount() {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select count(*) from orders where status = 'CANCELLED'";

        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new OrderTableException("Error is occurred by cancelledTotalCount: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return 0l;
    }

}
