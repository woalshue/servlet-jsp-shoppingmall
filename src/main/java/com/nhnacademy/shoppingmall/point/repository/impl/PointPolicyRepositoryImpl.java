package com.nhnacademy.shoppingmall.point.repository.impl;

import com.nhnacademy.shoppingmall.point.exception.PointPolicyException;
import com.nhnacademy.shoppingmall.point.repository.PointPolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class PointPolicyRepositoryImpl implements PointPolicyRepository {

    @Autowired
    private DataSource dataSource;

    @Override
    public int save(double rate) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "insert into point_policy(point_rate) values (?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, rate);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new PointPolicyException("Error");
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public Double findRecent() {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select point_rate from point_policy order by point_policy_id desc limit 1";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            throw new PointPolicyException("Error", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
            return null;
    }
}
