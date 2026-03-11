package com.nhnacademy.shoppingmall.address.repository.impl;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.excpetion.AddressTableException;
import com.nhnacademy.shoppingmall.address.repository.AddressRepository;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class AddressRepositoryImpl implements AddressRepository {

    private final static String SQL_LOG_FORMAT = "sql : {}, error : {}";

    // Key 인 address_id 를 반환함
    @Override
    public int save(Address address) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "insert into addresses (user_id, address) values (?, ?)";

        try (PreparedStatement psmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            psmt.setString(1, address.getUserId());
            psmt.setString(2, address.getAddressName());

            psmt.executeUpdate();

            try (ResultSet rs = psmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new AddressTableException("Error is occurred by saving addresses", e);
        }

        return 0;
    }

    // 특정 주소 하나만 지우는 거
    @Override
    public int deleteByAddressId(int addressId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "delete from addresses where address_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, addressId);

            return ps.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new AddressTableException("Error is occurred by delete address by userId: ", e);
        }
    }

    // 해당 사용자의 모든 주소 한 번에 삭제됨
    @Override
    public int deleteByUserId(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "delete from addresses where user_id = ?";

        try (PreparedStatement psmt = connection.prepareStatement(sql)) {
            psmt.setString(1, userId);

            return psmt.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new AddressTableException("Error is occurred by deleting addresses", e);
        }
    }

    @Override
    public int update(int addressId, String addressName) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        String sql = "update addresses set address = ? where address_id = ?";

        try (PreparedStatement psmt = connection.prepareStatement(sql)) {
            psmt.setString(1, addressName);
            psmt.setInt(2, addressId);

            return psmt.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new AddressTableException("Error is occurred by updating addresses", e);
        }
    }

    @Override
    public Optional<Address> findByAddressId(int addressId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select address_id, user_id, address from addresses where address_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, addressId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Address(
                            rs.getInt("address_id"),
                            rs.getString("user_id"),
                            rs.getString("address")
                    ));
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new AddressTableException("Error is occurred by find address: ", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Address> findByUserId(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select address_id, user_id, address from addresses where user_id = ?";
        List<Address> addressList = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    addressList.add(new Address(
                            rs.getInt("address_id"),
                            rs.getString("user_id"),
                            rs.getString("address")
                    ));
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new AddressTableException("Error is occurred by finding address with userId: ", e);
        }
        return addressList;
    }
}
