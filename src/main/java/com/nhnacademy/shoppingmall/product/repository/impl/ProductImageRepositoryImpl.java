package com.nhnacademy.shoppingmall.product.repository.impl;

import com.nhnacademy.shoppingmall.product.domain.ProductImage;
import com.nhnacademy.shoppingmall.product.exception.productimageexception.ProductImageException;
import com.nhnacademy.shoppingmall.product.repository.ProductImageRepository;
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
public class ProductImageRepositoryImpl implements ProductImageRepository {

    @Autowired
    private DataSource dataSource;

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    @Override
    public int save(int productId, String imageUrl) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "insert into product_images (product_id, image_url) values (?, ?);";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, productId);
            ps.setString(2, imageUrl);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductImageException("Error is occurred by saving product image: ", e);
        }
        return 0;
    }

    @Override
    public Optional<ProductImage> findByImageId(int imageId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select pi.image_id, pi.product_id, pi.image_url " +
                "from product_images pi " +
                "join products p on pi.product_id = p.product_id " +
                "where pi.image_id = ? and p.is_deleted = 0";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, imageId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new ProductImage(
                            rs.getInt("image_id"),
                            rs.getInt("product_id"),
                            rs.getString("image_url")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductImageException("Error is occurred by find image with id", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public List<ProductImage> findByProductId(int productId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select pi.image_id, pi.product_id, pi.image_url " +
                "from product_images pi " +
                "join products p on pi.product_id = p.product_id " +
                "where pi.product_id = ? and p.is_deleted = 0";

        List<ProductImage> imageList = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductImage productImage = new ProductImage(
                            rs.getInt("image_id"),
                            rs.getInt("product_id"),
                            rs.getString("image_url")
                    );

                    imageList.add(productImage);
                }
                return imageList;
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductImageException("Error is occurred by find image with id", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // 상품 수정 시 기존 이미지들 싹 밀고 새로 등록할 때 쓰이는 것
    // 수정할 때 기존 이미지 연결 기록을 굳이 is_deleted로 남겨둘 필요 없음
    // 이건 그냥 hard delete 로..
    @Override
    public int deleteByProductId(int productId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "delete from product_images where product_id = ?";

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setInt(1, productId);

            return psmt.executeUpdate();
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductImageException("Error is occurred by deleting product_images", e);
        }  finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }
}
