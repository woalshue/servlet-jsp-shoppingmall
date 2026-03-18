package com.nhnacademy.shoppingmall.cart.repository.impl;

import com.nhnacademy.shoppingmall.cart.domain.Cart;
import com.nhnacademy.shoppingmall.cart.exception.CartTableException;
import com.nhnacademy.shoppingmall.cart.repository.CartRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;

@Slf4j
@Repository
public class CartRepositoryImpl implements CartRepository {

    @Autowired
    private DataSource dataSource;

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    // 새 장바구니 생성 (데베에서 키 반환)
    @Override
    public int save(Cart cart) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "insert into carts (user_id, created_at) values (?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cart.getUserId());
            ps.setTimestamp(2, Timestamp.valueOf(cart.getCreatedAt()));

            ps.executeUpdate();

            try(ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CartTableException("Error is occurred by save cart: ", e);

        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return 0;
    }

    // 유저아이디로 해당 유저의 카트아이디 조회 (어차피 하나만 가지고 있을거임)
    @Override
    public int findCartIdByUserId(String userId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select cart_id from carts where user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CartTableException("Error is occurred by finding cart_id by user_id: ", e);

        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        // TODO (재민) 이거 0 리턴한다 .. 집중해라 .. 옵셔널로 안 감는다 ..
        return 0; // 파라미터로 받은 유저아이디로 못 찾으면 0 리턴 (어차피 유저 한 명당 카트아이디 한 명)
    }

    // 유저아이디로 해당 유저의 장바구니 삭제 (회원 탈퇴 등 시)
    @Override
    public int deleteCartByUserId(String userId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "delete from carts where user_id = ?";

        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);

            return ps.executeUpdate();

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CartTableException("Error is occurred by delete cart: ", e);

        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }
}
