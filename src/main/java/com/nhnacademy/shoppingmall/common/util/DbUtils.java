package com.nhnacademy.shoppingmall.common.util;


import com.nhnacademy.shoppingmall.common.mvc.exception.NonConnectionException;
import org.apache.commons.dbcp2.BasicDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Properties;


/**
 //todo#1-1 {ip},{database},{username},{password} 설정
 //todo#1-2 initialSize, maxTotal, maxIdle, minIdle 은 모두 5로 설정합니다.
 //todo#1-3 Validation Query를 설정하세요
 //todo#1-4 적절히 변경하세요
 */

public class DbUtils {
    @SuppressWarnings("java:S1118")
    public DbUtils() {
        throw new IllegalStateException("Utility class");
    }

    private static final DataSource DATASOURCE;

    static {
        Properties properties = new Properties();
        try(InputStream inputStream = DbUtils.class.getClassLoader().getResourceAsStream("db.properties")) {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new NonConnectionException("db.propertices load failed");
        }
        String url = properties.getProperty("db.url");
        String userName = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        BasicDataSource basicDataSource = new BasicDataSource();
        try {
            basicDataSource.setDriver(new com.mysql.cj.jdbc.Driver());
        } catch (SQLException e) {
            throw new NonConnectionException("driver load failed");
        }

        basicDataSource.setUrl(url);
        basicDataSource.setUsername(userName);
        basicDataSource.setPassword(password);

        basicDataSource.setInitialSize(5);
        basicDataSource.setMaxTotal(5);
        basicDataSource.setMaxIdle(5);
        basicDataSource.setMinIdle(5);

        basicDataSource.setMaxWait(Duration.ofSeconds(2));
        basicDataSource.setValidationQuery("select 1");
        basicDataSource.setTestOnBorrow(true);

        DATASOURCE = basicDataSource;

    }

    public static DataSource getDataSource() {
        return DATASOURCE;
    }

}
