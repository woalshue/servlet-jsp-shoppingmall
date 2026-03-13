package com.nhnacademy.shoppingmall.point.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.point.domain.PointPolicy;
import com.nhnacademy.shoppingmall.point.domain.RatePointPolicy;
import com.nhnacademy.shoppingmall.point.exception.PointPolicyException;
import com.nhnacademy.shoppingmall.point.repository.PointPolicyRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PointPolicyRepositoryImpl implements PointPolicyRepository {


    @Override
    public int save(double rate) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "insert into point_policy(point_rate) values (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, rate);
            return ps.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            throw new PointPolicyException("Error");
        }
    }

    @Override
    public Double findRecent() {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select point_rate from point_policy order by point_policy_id desc limit 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            throw new PointPolicyException("Error", e);
        }
            return null;
    }
}
