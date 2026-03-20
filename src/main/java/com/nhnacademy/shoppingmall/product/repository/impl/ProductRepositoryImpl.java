package com.nhnacademy.shoppingmall.product.repository.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductTableException;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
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
public class ProductRepositoryImpl implements ProductRepository {

    @Autowired
    private DataSource dataSource;

    private static final String SQL_LOG_FORMAT = "sql: {}, error: {}";

    @Override
    public int save(Product product) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "insert into products (product_name, description, price, thumbnail, stock, created_at, vendor) values (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement psmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);) {
            psmt.setString(1, product.productName());
            psmt.setString(2, product.description());
            psmt.setInt(3, product.price());
            psmt.setString(4, product.thumbnail());
            psmt.setInt(5, product.stock());
            psmt.setTimestamp(6, Timestamp.valueOf(product.createdAt()));
            psmt.setString(7, product.vendor());

            psmt.executeUpdate();

            try (ResultSet rs = psmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Product Save Error", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

    }

    @Override
    public Optional<Product> findById(int productId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from products where product_id = ? AND is_deleted = 0";

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setInt(1, productId);

            try (ResultSet rs = psmt.executeQuery()) {
                if (rs.next()) {
                    Product product = new Product(
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("description"),
                            rs.getInt("price"),
                            rs.getString("thumbnail"),
                            rs.getInt("stock"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getString("vendor")
                    );

                    return Optional.of(product);
                }
            }

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Product FindById Error", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return Optional.empty();
    }

    @Override
    public long totalCount() {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select count(*) from products where is_deleted = 0";

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            try (ResultSet rs = psmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
                return 0l;
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Error is occurred by counting products", e);
        }  finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

    }

    @Override
    public Page<Product> findByProductName(String name, int page, int pageSize) {
        Connection connection = DataSourceUtils.getConnection(dataSource);

        // 검색 결과의 전체 개수 조회 (페이징 계산용)
        String countSql = "select count(*) from products where products.product_name like ? AND is_deleted = 0";

        // 검색 결과 페이징 조회
        String dataSql = "select * from products where products.product_name like ? AND products.is_deleted = 0 limit ? offset ?";

        List<Product> products = new ArrayList<>();
        long totalCount = 0;

        try {
            try (PreparedStatement psmt = connection.prepareStatement(countSql);) {
                psmt.setString(1, "%" + name + "%"); // 부분 일치 검색

                try (ResultSet rs = psmt.executeQuery()) {
                    if (rs.next()) {
                        totalCount = rs.getLong(1);
                    }
                }
            }

            try (PreparedStatement psmt = connection.prepareStatement(dataSql)) {
                int offset = (page - 1) * pageSize;

                psmt.setString(1, "%" + name + "%");
                psmt.setInt(2, pageSize);
                psmt.setInt(3, offset);

                try (ResultSet rs = psmt.executeQuery()) {
                    while (rs.next()) {
                        Product product = new Product(
                                rs.getInt("product_id"),
                                rs.getString("product_name"),
                                rs.getString("description"),
                                rs.getInt("price"),
                                rs.getString("thumbnail"), // index 페이지용 썸네일
                                rs.getInt("stock"),
                                rs.getTimestamp("created_at").toLocalDateTime(),
                                rs.getString("vendor")
                        );

                        products.add(product);
                    }
                }
            }
        } catch (SQLException e) {
            log.error("Error is occurred by findByProductName");
            throw new ProductTableException("Error is occurred by findByProductName", e);
        }  finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return new Page<>(products, totalCount, page, pageSize);
    }

    @Override
    public Page<Product> findAll(int page, int pageSize) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String countSql = "select count(*) from products where is_deleted = 0";

        String sql = "select * from products where is_deleted = 0 order by created_at asc limit ?, ?";

        List<Product> products = new ArrayList<>();
        long totalCount = 0;

        try{
            try (PreparedStatement psCount = connection.prepareStatement(countSql)) {

                try (ResultSet rs = psCount.executeQuery()) {
                    if(rs.next()) {
                        totalCount = rs.getLong(1);
                    }
                }
            }

            try(PreparedStatement ps = connection.prepareStatement(sql)) {
                int offset = (page - 1) * pageSize;

                ps.setInt(1, offset);
                ps.setInt(2, pageSize);

                try (ResultSet rs = ps.executeQuery();) {
                    while (rs.next()) {
                        Product product = new Product(
                                rs.getInt("product_id"),
                                rs.getString("product_name"),
                                rs.getString("description"),
                                rs.getInt("price"),
                                rs.getString("thumbnail"),
                                rs.getInt("stock"),
                                rs.getTimestamp("created_at").toLocalDateTime(),
                                rs.getString("vendor")
                        );
                        products.add(product);
                    }
                }
            }

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Error is occurred by listing products: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return new Page<>(products, totalCount, page, pageSize);
    }

    @Override
    public int update(Product product) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update products set product_name = ?, description = ?, price = ?, thumbnail = ?, stock = ?, vendor = ? where product_id = ?";

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setString(1, product.productName());
            psmt.setString(2, product.description());
            psmt.setInt(3, product.price());
            psmt.setString(4, product.thumbnail());
            psmt.setInt(5, product.stock());
            psmt.setString(6, product.vendor());
            psmt.setInt(7, product.productId());

            return psmt.executeUpdate();
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Error is occurred by updating products: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public int updateStock(int productId, int quantity) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update products set stock = stock + ? where product_id = ? AND is_deleted = 0";

        try (PreparedStatement psmt = connection.prepareStatement(sql)) {
            psmt.setInt(1, quantity); // 이 메서드 호출부에서 빼야 하는 거면 파라미터로 음수를 넘겨줄거임 (주문) <-> 더해야 하는 거면 양수 넘겨줄거임 (취소 OR 재고충족)
            psmt.setInt(2, productId);

            return psmt.executeUpdate();
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Error is occurred by updating Stock", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public int delete(int productId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "update products set is_deleted = 1 where product_id = ?";

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setInt(1, productId);

            return psmt.executeUpdate();
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Error is occurred by deleting products: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public int findStockByProductId(int productId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select stock from products where product_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Error is occurred by finding stock by product_id: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return 0;

    }

    @Override
    public List<Product> findAllProduct() {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from products where is_deleted = 0";

        List<Product> products = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product(
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("description"),
                            rs.getInt("price"),
                            rs.getString("thumbnail"),
                            rs.getInt("stock"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getString("vendor")
                    );

                    products.add(product);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Error is occurred by find all product list(not page): ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return products;
    }

    @Override
    public List<Product> findByProductName(String keyword) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select * from products where product_name like ? AND is_deleted = 0";

        List<Product> products = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    Product product = new Product(
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("description"),
                            rs.getInt("price"),
                            rs.getString("thumbnail"),
                            rs.getInt("stock"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getString("vendor")
                    );

                    products.add(product);
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Error is occurred by finding products by product name", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return products;
    }

    @Override
    public Page<Product> findByCategory(int categoryId, int page, int pageSize) {

        Connection connection = DataSourceUtils.getConnection(dataSource);
        String countSql = "select count(*) from products p " +
                "join product_categories pc on p.product_id = pc.product_id " +
                "where pc.category_id = ? AND p.is_deleted = 0";

        String sql = "select p.* from products p " +
                "join product_categories pc on p.product_id = pc.product_id " +
                "where pc.category_id = ? AND p.is_deleted = 0 " +
                "order by p.created_at asc limit ? offset ?";

        List<Product> products = new ArrayList<>();
        long totalCount = 0;

        try {
            try (PreparedStatement psCount = connection.prepareStatement(countSql)) {
                psCount.setInt(1, categoryId);

                try(ResultSet rs = psCount.executeQuery()) {
                    if(rs.next()) {
                        totalCount = rs.getLong(1);
                    }
                }
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int offset = (page - 1) * pageSize;

                ps.setInt(1, categoryId);
                ps.setInt(2, pageSize);
                ps.setInt(3, offset);

                try(ResultSet rs = ps.executeQuery()) {
                    while(rs.next()) {
                        products.add(new Product(
                                rs.getInt("product_id"),
                                rs.getString("product_name"),
                                rs.getString("description"),
                                rs.getInt("price"),
                                rs.getString("thumbnail"),
                                rs.getInt("stock"),
                                rs.getTimestamp("created_at").toLocalDateTime(),
                                rs.getString("vendor")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());
            throw new ProductTableException("Error is occurred by findByCategory: ", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return new Page<>(products, totalCount, page, pageSize);
    }

    @Override
    public int getStockForUpdate(int productId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "select stock from products where product_id = ? for update";
        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            log.error(SQL_LOG_FORMAT, sql, e.getMessage());

            throw new ProductTableException("Error is getting stock for update", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return 0;
    }
}
