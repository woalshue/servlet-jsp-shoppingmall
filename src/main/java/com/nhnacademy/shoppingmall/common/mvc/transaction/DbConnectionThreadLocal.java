package com.nhnacademy.shoppingmall.common.mvc.transaction;

import com.nhnacademy.shoppingmall.common.util.DbUtils;
import com.nhnacademy.shoppingmall.common.mvc.exception.NonConnectionException;
import com.nhnacademy.shoppingmall.common.util.DbUtils;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.sql.SQLException;

/**
        //todo#2-1 - connection pool에서 connectionThreadLocal에 connection을 할당합니다.
        //todo#2-2 connection의 Isolation level을 READ_COMMITED를 설정 합니다.
        //todo#2-3 auto commit 을 false로 설정합니다.
        //todo#2-4 사용이 완료된 connection은 close를 호출하여 connection pool에 반환합니다.
        //todo#2-5 getSqlError() 에러가 존재하면 rollback 합니다.
        //todo#2-6 getSqlError() 에러가 존재하지 않다면 commit 합니다.
        //todo#2-7 현제 사용하고 있는 connection을 재 사용할 수 없도록 connectionThreadLocal을 초기화 합니다.
 */

@Slf4j
public class DbConnectionThreadLocal {
    private static final ThreadLocal<Connection> connectionThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> sqlErrorThreadLocal = ThreadLocal.withInitial(() -> false);

    public static void initialize() {
        Connection connection; // null
        try {
            connection = DbUtils.getDataSource().getConnection();
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new NonConnectionException("connection failed");
        }
        connectionThreadLocal.set(connection);
    }

    public static Connection getConnection() {
        return connectionThreadLocal.get();
    }

    public static void setSqlError(boolean sqlError) {
        sqlErrorThreadLocal.set(sqlError);
    }

    public static boolean getSqlError() {
        return sqlErrorThreadLocal.get();
    }

    public static void reset() {
        Connection connection = connectionThreadLocal.get();

        if (Objects.nonNull(connection)) {
            try {
                if (getSqlError()) {
                    //todo#2-5 getSqlError() 에러가 존재하면 rollback 합니다.
                    connection.rollback();
                    log.debug("에러 발생 -> 트랜잭션 롤백");
                } else {
                    //todo#2-6 getSqlError() 에러가 존재하지 않다면 commit 합니다.
                    connection.commit();
                    log.debug("트랜잭션 커밋");
                }
            } catch (SQLException e) {
                log.error("트랜잭션 종료 처리 중 오류 발생", e);
                throw new RuntimeException(e);
            } finally {
                try {
                    //todo#2-4 사용이 완료된 connection은 close를 호출하여 connection pool에 반환합니다.
                    connection.close();
                } catch (SQLException e) {
                    throw new NonConnectionException("Error is occurred by sql, %s, %s".formatted(e.getMessage(), e));
                }
                //todo#2-7 현제 사용하고 있는 connection을 재 사용할 수 없도록 connectionThreadLocal을 초기화 합니다.
                connectionThreadLocal.remove();
                sqlErrorThreadLocal.remove();
            }
        }
    }
}
