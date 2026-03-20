package com.nhnacademy.shoppingmall.cart.repository.impl;

import com.nhnacademy.shoppingmall.cart.domain.CartItem;
import com.nhnacademy.shoppingmall.cart.domain.CartViewDto;
import com.nhnacademy.shoppingmall.cart.exception.CartItemTableException;
import com.nhnacademy.shoppingmall.cart.repository.CartItemRepository;
import lombok.extern.slf4j.Slf4j;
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
public class CartItemRepositoryImpl implements CartItemRepository {

    @Autowired
    private DataSource dataSource;

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    // 장바구니에 상품 추가
    @Override
    public int save(CartItem item) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "insert into cart_items (cart_id, product_id, quantity, created_at) values (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getCartId());
            ps.setInt(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setTimestamp(4, Timestamp.valueOf(item.getCreatedAt()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CartItemTableException("Error is occurred by save order items: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return 0;
    }

    // 장바구니 내의 모든 상품 조회
    // 상품 이름 / 가격 도 나와야 함
    @Override
    public List<CartViewDto> findAllByCartId(int cartId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql =
                "select ci.cart_item_id as 카트아이디, " +
                        "ci.product_id as 상품아이디, " +
                        "p.product_name as 상품명, " +
                        "p.price as 상품가격, " +
                        "ci.quantity as 수량, " +
                        "(p.price * ci.quantity) as 총_가격 " +
                        "from cart_items ci join products p on ci.product_id = p.product_id " +
                        "where ci.cart_id = ?";

        List<CartViewDto> cartItemList = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, cartId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartViewDto cartViewDto = new CartViewDto(
                            rs.getInt("카트아이디"),
                            rs.getInt("상품아이디"),
                            rs.getString("상품명"),
                            rs.getInt("상품가격"),
                            rs.getInt("수량"),
                            rs.getInt("총_가격")
                    );

                    cartItemList.add(cartViewDto);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CartItemTableException("Error is occurred by find all cartId: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return cartItemList;
    }

    // 특정 상품이 이미 담겨있는지 확인 (중복체크할떄 쓸듯)
    // 장바구니에 이미 상품이 있으면 -> update를 해야 하고
    // 장바구니에 없으면 -> insert를 해야 하기 때문
    @Override
    public Optional<CartItem> findByCartIdAndProductId(int cartId, int productId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from cart_items where cart_id = ? AND product_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, cartId);
            ps.setInt(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new CartItem(
                            rs.getInt("cart_item_id"),
                            rs.getInt("cart_id"),
                            rs.getInt("product_id"),
                            rs.getInt("quantity"),
                            rs.getTimestamp("created_at").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CartItemTableException("Error is occurred by finding CartItem by cart_id AND product_id: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return Optional.empty();
    }

    // 특정 상품 수량 변경하기
    @Override
    public int updateQuantity(String userId, int cartItemId, int quantity) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update cart_items ci " +
                "join carts c on ci.cart_id = c.cart_id " +
                "set ci.quantity = ? " +
                "where ci.cart_item_id = ? AND c.user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);
            ps.setString(3, userId);

            return ps.executeUpdate();
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CartItemTableException("Error is occurred by updating quantity: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // 특정 상품 삭제
    @Override
    public int delete(String userId, int cartItemId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "delete ci from cart_items ci " +
                "join carts c on ci.cart_id = c.cart_id " +
                "where ci.cart_item_id = ? and c.user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, cartItemId);
            ps.setString(2, userId);

            return ps.executeUpdate();

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CartItemTableException("Error is occurred by deleting by cart_id: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // 장바구니 비우기
    @Override
    public int deleteAllByCartId(String userId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "delete ci from cart_items ci " +
                "join carts c on ci.cart_id = c.cart_id " +
                "where c.user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);

            return ps.executeUpdate();
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CartItemTableException("Error is occurred by deleting All by cart_id: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }
}
