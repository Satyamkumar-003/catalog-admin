package com.catalog.admin.dao;

import com.catalog.admin.model.Product;
import io.vertx.core.Future;
import io.vertx.mysqlclient.MySQLClient;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDao {

    private static final Logger log = LoggerFactory.getLogger(ProductDao.class);

    private final MySQLPool pool;

    public ProductDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(Product product) {
        String sql = "INSERT INTO products (department_id, brand_id, name, description, " +
                     "base_price, threshold_price, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(
                        product.getDepartmentId(),
                        product.getBrandId(),
                        product.getName(),
                        product.getDescription(),
                        product.getBasePrice(),
                        product.getThresholdPrice(),
                        product.getStatus()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<List<Product>> findAll() {
        String sql = "SELECT id, department_id, brand_id, name, description, " +
                     "base_price, threshold_price, status, created_at, updated_at " +
                     "FROM products ORDER BY id";
        return pool.preparedQuery(sql)
                .execute(Tuple.tuple())
                .map(this::mapRows);
    }

    public Future<Optional<Product>> findById(Long id) {
        String sql = "SELECT id, department_id, brand_id, name, description, " +
                     "base_price, threshold_price, status, created_at, updated_at " +
                     "FROM products WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(this::mapSingle);
    }

    public Future<Integer> update(Long id, Product product) {
        String sql = "UPDATE products SET department_id = ?, brand_id = ?, name = ?, " +
                     "description = ?, base_price = ?, threshold_price = ?, status = ? WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(
                        product.getDepartmentId(),
                        product.getBrandId(),
                        product.getName(),
                        product.getDescription(),
                        product.getBasePrice(),
                        product.getThresholdPrice(),
                        product.getStatus(),
                        id))
                .map(RowSet::rowCount);
    }

    public Future<Integer> deleteById(Long id) {
        String sql = "DELETE FROM products WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(RowSet::rowCount);
    }

    private List<Product> mapRows(RowSet<Row> rows) {
        List<Product> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private Optional<Product> mapSingle(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        return Optional.of(mapRow(rows.iterator().next()));
    }

    private Product mapRow(Row row) {
        return Product.builder()
                .id(row.getLong("id"))
                .departmentId(row.getLong("department_id"))
                .brandId(row.getLong("brand_id"))
                .name(row.getString("name"))
                .description(row.getString("description"))
                .basePrice(toBigDecimal(row, "base_price"))
                .thresholdPrice(toBigDecimal(row, "threshold_price"))
                .status(row.getString("status"))
                .createdAt(row.getLocalDateTime("created_at"))
                .updatedAt(row.getLocalDateTime("updated_at"))
                .build();
    }

    private BigDecimal toBigDecimal(Row row, String column) {
        return row.getNumeric(column) != null
                ? row.getNumeric(column).bigDecimalValue()
                : null;
    }
}
