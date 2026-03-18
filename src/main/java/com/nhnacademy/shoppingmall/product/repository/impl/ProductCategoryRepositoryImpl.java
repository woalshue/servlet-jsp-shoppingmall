package com.nhnacademy.shoppingmall.product.repository.impl;

import com.nhnacademy.shoppingmall.product.domain.Category;
import com.nhnacademy.shoppingmall.product.exception.productCategoryException.ProductCategoryTableException;
import com.nhnacademy.shoppingmall.product.repository.ProductCategoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Repository
public class ProductCategoryRepositoryImpl implements ProductCategoryRepository {

    @Autowired
    private DataSource dataSource;

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    @Override
    public int save(int productId, int categoryId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "insert into product_categories (product_id, category_id) values (?, ?)";

        try (PreparedStatement psmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);) {
            psmt.setInt(1, productId);
            psmt.setInt(2, categoryId);

            psmt.executeUpdate();

            try (ResultSet rs = psmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return  0;
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductCategoryTableException("Error is occurred by saving product_categories : {}", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public int deleteByProductId(int productId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "delete from product_categories where product_id = ?";

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setInt(1, productId);

            return psmt.executeUpdate();
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductCategoryTableException("Error is occurred by deleting product_categories : {}", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public List<Category> findCategoriesByProductId(int productId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select c.category_id, c.name " +
                "from categories c " +
                "join product_categories pc on c.category_id = pc.category_id " +
                "where pc.product_id = ? AND c.is_deleted = 0";

        List<Category> categories = new ArrayList<>();

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setInt(1, productId);

            try (ResultSet rs = psmt.executeQuery()) {
                while (rs.next()) {
                    Category category = new Category(
                            rs.getInt("category_id"),
                            rs.getString("name")
                    );
                    categories.add(category);
                }
                return categories;
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductCategoryTableException("Error is occurred by findCategoryIdByProductId : {}", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }
}
