package com.nhnacademy.shoppingmall.user.repository.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductTableException;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.exception.UserTableException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * //todo#3-1 회원의 아이디와 비밀번호를 이용해서 조회하는 코드 입니다.(로그인) 해당 코드는 SQL Injection이 발생합니다. SQL Injection이 발생하지 않도록 수정하세요.
 * //todo#3-2 회원조회
 * //todo#3-3 회원등록, executeUpdate()을 반환합니다.
 * //todo#3-4 회원삭제, executeUpdate()을 반환합니다.
 * //todo#3-5 회원수정, executeUpdate()을 반환합니다.
 * //todo#3-6, 마지막 로그인 시간 업데이트, executeUpdate()을 반환합니다.
 * //todo#3-7 userId와 일치하는 회원의 count를 반환합니다.
 */
@Slf4j
@Repository
public class UserRepositoryImpl implements UserRepository {

    @Autowired
    private DataSource dataSource;

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    @Override
    public Optional<User> findByUserIdAndUserPassword(String userId, String userPassword) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select user_id, user_name, user_password, user_birth, user_auth, user_point, created_at, latest_login_at, is_deleted from users where user_id = ? and user_password = ? and is_deleted = 0;";  // 비밀번호 해쉬(Bcrypt)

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
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to find user by id and password", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findById(String userId) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select user_id, user_name, user_password, user_birth, user_auth, user_point, created_at, latest_login_at, is_deleted from users where user_id = ? and is_deleted = 0;";

        log.debug("sql:{}", sql);

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapToUser(rs));
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to find user by id", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return Optional.empty();
    }

    @Override
    public int save(User user) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "insert into users(user_id, user_name, user_password, user_birth, user_auth, user_point, created_at, latest_login_at) values (?, ?, ?, ?, ?, ?, ?, ?);";

        log.debug("sql:{}", sql);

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
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to save user: %s".formatted(e.getClass().getName()), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public int deleteByUserId(String userId) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update users set is_deleted = 1 where user_id = ?";

        log.debug("sql:{}", sql);

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, userId);

            return ps.executeUpdate();
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to delete user with id", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public int update(User user) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update users set user_name = ?, user_password = ?, user_birth = ?, user_auth = ?, user_point = ? where user_id = ? and is_deleted = 0;";

        log.debug("sql:{}", sql);

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getUserName());
            ps.setString(2, user.getUserPassword());
            ps.setString(3, user.getUserBirth());
            ps.setString(4, user.getUserAuth().name());
            ps.setInt(5, user.getUserPoint());
            ps.setString(6, user.getUserId());
            return ps.executeUpdate();

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to update user", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public void updateUser(String userId, String userName, String userPassword) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update users set user_name = ?, user_password = ? where user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userName);
            ps.setString(2, userPassword);
            ps.setString(3, userId);

            ps.executeUpdate();

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e);
            throw new UserTableException("Error is occurred by updating user: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }


    @Override
    public int updateLatestLoginAtByUserId(String userId, LocalDateTime latestLoginAt) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update users set latest_login_at = ? where user_id = ? and is_deleted = 0";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(latestLoginAt));
            ps.setString(2, userId);
            return ps.executeUpdate();

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to update Latest Login", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

    }

    @Override
    public int countByUserId(String userId) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select count(*) from users where user_id = ? and is_deleted = 0";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to count user with id", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return 0;
    }

    @Override
    public int updateUserPoint(String userId, int point) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update users set user_point = user_point + ? where user_id = ? AND users.user_point + ? >= 0 AND is_deleted = 0;";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, point);
            ps.setString(2, userId);
            ps.setInt(3, point);

            return ps.executeUpdate();
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Failed to update user point", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // active 유저 전체 카운트
    @Override
    public long totalCount() {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select count(*) from users where is_deleted = 0";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Error is occurred by count alive users: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return 0l;
    }

    // 소프트삭제 되었든 안 되었든 다 가져오는 거
    @Override
    public Page<User> findAllUsers(int page, int pageSize) {

        Connection connection = DataSourceUtils.getConnection(dataSource);

        String sql = "select * from users order by created_at desc limit ? offset ?";
        String countSql = "select count(*) from users";

        List<User> users = new ArrayList<>();
        long totalCount = 0;

        try {
            try (PreparedStatement psCount = connection.prepareStatement(countSql)) {
                try (ResultSet rsCount = psCount.executeQuery()) {
                    if (rsCount.next()) {
                        totalCount = rsCount.getLong(1);
                    }
                }
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int offset = (page - 1) * pageSize;

                ps.setInt(1, pageSize);
                ps.setInt(2, offset);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        users.add(mapToUser(rs));
                    }
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Error is occurred by finding all users", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(users, totalCount, page, pageSize);
    }


    @Override
    public Page<User> findAllUsersActive(int page, int pageSize) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from users where is_deleted = 0 order by created_at desc limit ? offset ?";
        String countSql = "select count(*) from users where is_deleted = 0";

        List<User> users = new ArrayList<>();
        long totalcount = 0;

        try {
            try (PreparedStatement psCount = connection.prepareStatement(countSql)) {
                try (ResultSet rsCount = psCount.executeQuery()) {
                    if (rsCount.next()) {
                        totalcount = rsCount.getLong(1);
                    }
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int offset = (page - 1) * pageSize;

                ps.setInt(1, pageSize);
                ps.setInt(2, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        users.add(mapToUser(rs));
                    }
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Error is occurred by finding Active users", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(users, totalcount, page, pageSize);
    }

    @Override
    public Page<User> findAllUsersDeleted(int page, int pageSize) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from users where is_deleted = 1 order by created_at desc limit ? offset ?";
        String countSql = "select count(*) from users where is_deleted = 1";

        List<User> users = new ArrayList<>();
        long totalcount = 0;

        try {
            try (PreparedStatement psCount = connection.prepareStatement(countSql)) {
                try (ResultSet rsCount = psCount.executeQuery()) {
                    if (rsCount.next()) {
                        totalcount = rsCount.getLong(1);
                    }
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int offset = (page - 1) * pageSize;

                ps.setInt(1, pageSize);
                ps.setInt(2, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        users.add(mapToUser(rs));
                    }
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Error is occurred by finding Active users", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(users, totalcount, page, pageSize);
    }

    @Override
    public Page<User> findRoleUsers(int page, int pageSize) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String countSql = "select count(*) from users where user_auth = 'ROLE_USER'";
        String sql = "select * from users where user_auth = 'ROLE_USER' order by created_at limit ? offset ?";

        List<User> users = new ArrayList<>();
        long totalcount = 0;

        try {
            try (PreparedStatement psCount = connection.prepareStatement(countSql)) {
                try (ResultSet rsCount = psCount.executeQuery()) {
                    if (rsCount.next()) {
                        totalcount = rsCount.getLong(1);
                    }
                }
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int offset = (page - 1) * pageSize;

                ps.setInt(1, pageSize);
                ps.setInt(2, offset);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        users.add(mapToUser(rs));
                    }
                }

            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Error is occurred by find ROLE_USER", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(users, totalcount, page, pageSize);
    }

    @Override
    public Page<User> findRoleAdmin(int page, int pageSize) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String countSql = "select  count(*) from users where user_auth = 'ROLE_ADMIN'";
        String sql = "select * from users where user_auth = 'ROLE_ADMIN' order by created_at limit ? offset ?";

        List<User> users = new ArrayList<>();
        long totalCount = 0;
        try {
            try (PreparedStatement ps = connection.prepareStatement(countSql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalCount = rs.getLong(1);
                    }
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int offset = (page - 1) * pageSize;

                ps.setInt(1, pageSize);
                ps.setInt(2, offset);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        users.add(mapToUser(rs));
                    }
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new UserTableException("Error is occurred by find ROLE_ADMIN", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return new Page<>(users, totalCount, page, pageSize);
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
                Optional.ofNullable(rs.getTimestamp("latest_login_at")).map(Timestamp::toLocalDateTime).orElse(null),
                rs.getBoolean("is_deleted")
        );
    }

}