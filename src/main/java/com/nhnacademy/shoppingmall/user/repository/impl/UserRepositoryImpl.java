package com.nhnacademy.shoppingmall.user.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.annotation.Repository;
import com.nhnacademy.shoppingmall.user.exception.UserTableException;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

/**
//todo#3-1 회원의 아이디와 비밀번호를 이용해서 조회하는 코드 입니다.(로그인) 해당 코드는 SQL Injection이 발생합니다. SQL Injection이 발생하지 않도록 수정하세요.
//todo#3-2 회원조회
//todo#3-3 회원등록, executeUpdate()을 반환합니다.
//todo#3-4 회원삭제, executeUpdate()을 반환합니다.
//todo#3-5 회원수정, executeUpdate()을 반환합니다.
//todo#3-6, 마지막 로그인 시간 업데이트, executeUpdate()을 반환합니다.
//todo#3-7 userId와 일치하는 회원의 count를 반환합니다.
 */

@Slf4j
public class UserRepositoryImpl implements UserRepository {

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    @Override
    public Optional<User> findByUserIdAndUserPassword(String userId, String userPassword) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select user_id, user_name, user_password, user_birth, user_auth, user_point, created_at, latest_login_at from users where user_id = ? and user_password = ? and is_deleted = 0;";  // 비밀번호 해쉬(Bcrypt)

        log.debug("sql:{}", sql);

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, userPassword);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapToUser(rs));
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to find user by id and password", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findById(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select user_id, user_name, user_password, user_birth, user_auth, user_point, created_at, latest_login_at from users where user_id = ? and is_deleted = 0;";
        log.debug("sql:{}", sql);
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapToUser(rs));
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to find user by id", e);
        }
        return Optional.empty();
    }

    @Override
    public int save(User user) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "insert into users(user_id, user_name, user_password, user_birth, user_auth, user_point, created_at, latest_login_at) values (?, ?, ?, ?, ?, ?, ?, ?);";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getUserId());
            ps.setString(2, user.getUserName());
            ps.setString(3, user.getUserPassword());
            ps.setString(4, user.getUserBirth());
            ps.setString(5, user.getUserAuth().name());
            ps.setInt(6, user.getUserPoint());
            ps.setTimestamp(7, Timestamp.valueOf(user.getCreatedAt()));
            ps.setTimestamp(8, user.getLatestLoginAt() != null ? Timestamp.valueOf(user.getLatestLoginAt()) : null);
            return ps.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to save user: %s".formatted(e.getClass().getName()), e);
        }
    }

    @Override
    public int deleteByUserId(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "update users set is_deleted = 1, user_id = 'deleted_' + ? + '_' + ?  where user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, userId);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            return ps.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to delete user with id", e);
        }
    }

    @Override
    public int update(User user) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "update users set user_name = ?, user_password = ?, user_birth = ?, user_auth = ?, user_point = ? where user_id = ? and is_deleted = 0;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getUserName());
            ps.setString(2, user.getUserPassword());
            ps.setString(3, user.getUserBirth());
            ps.setString(4, user.getUserAuth().name());
            ps.setInt(5, user.getUserPoint());
            ps.setString(6, user.getUserId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to update user", e);
        }
    }

    @Override
    public int updateLatestLoginAtByUserId(String userId, LocalDateTime latestLoginAt) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "update users set latest_login_at = ? where user_id = ? and is_deleted = 0;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(latestLoginAt));
            ps.setString(2, userId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to update Latest Login", e);
        }
    }

    @Override
    public int countByUserId(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select count(*) from users where user_id = ? and is_deleted = 0;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to count user with id", e);
        }
        return 0;
    }

    @Override
    public int updateUserPoint(String userId, int point) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "update users set user_point = user_point + ? where user_id = ? AND users.user_point + ? >= 0 AND is_deleted = 0;";

        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, point);
            ps.setString(2, userId);
            ps.setInt(3, point);

            return ps.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to update user point", e);
        }
    }

    private User mapToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getString("user_id"),
                rs.getString("user_name"),
                rs.getString("user_password"),
                rs.getString("user_birth"),
                User.Auth.valueOf(rs.getString("user_auth")),
                rs.getInt("user_point"),
                Optional.ofNullable(rs.getTimestamp("created_at")).map(Timestamp::toLocalDateTime).orElse(null),
                Optional.ofNullable(rs.getTimestamp("latest_login_at")).map(Timestamp::toLocalDateTime).orElse(null)
        );
    }
}

