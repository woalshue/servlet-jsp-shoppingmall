package com.nhnacademy.shoppingmall.product.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.mvc.annotation.Repository;
import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.exception.categoryexception.CategoryTableException;
import com.nhnacademy.shoppingmall.product.repository.CategoryRepository;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class CategoryRepositoryImpl implements CategoryRepository {

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    @Override
    public int save(String name) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "insert into categories (name) values (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CategoryTableException("Error is occurred by save category: ", e);
        }
        return 0;
    }

    @Override
    public Optional<Category> findById(int categoryId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select category_id, name from categories where category_id = ? AND is_deleted = 0";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, categoryId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Category(
                            rs.getInt("category_id"),
                            rs.getString("name")
                    ));
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CategoryTableException("Error is occurred by find category with id: ", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Category> findAll() {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select category_id, name from categories where is_deleted = 0";
        List<Category> categoryList = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                categoryList.add(new Category(
                        rs.getInt("category_id"),
                        rs.getString("name")
                ));
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CategoryTableException("Error is occurred by find all category with id: ", e);
        }
        return categoryList;
    }

    @Override
    public int update(Category category) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "update categories set name = ? where category_id = ?";
        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setString(1, category.name());
            psmt.setInt(2, category.categoryId());

            return psmt.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CategoryTableException("Error is occurred by updating categories: ", e);
        }
    }

    @Override
    public int deleteById(int categoryId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "update categories set categories.is_deleted = 1 where category_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, categoryId);

            return ps.executeUpdate();
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CategoryTableException("Error is occurred by delete category with id: ", e);
        }
    }

    @Override
    public int countById(int categoryId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select count(*) from categories where category_id = ? AND is_deleted = 0";
        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setInt(1, categoryId);

            try (ResultSet rs = psmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CategoryTableException("Error is occurred by counting with category id: ", e);
        }
        return 0;
    }

    @Override
    public List<Category> getCategories() {
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select * from categories where is_deleted = 0";

        List<Category> categoryList = new ArrayList<>();

        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categoryList.add(new Category(
                            rs.getInt("category_id"),
                            rs.getString("name")
                    ));
                }
            }
        } catch (SQLException e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new CategoryTableException("Error is occurred by getCategories: ", e);
        }

        return categoryList;
    }
}
