package com.catalog.admin.dao;

import com.catalog.admin.model.Department;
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

public class DepartmentDao {

    private static final Logger log = LoggerFactory.getLogger(DepartmentDao.class);

    private final MySQLPool pool;

    public DepartmentDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(Department department) {
        String sql = "INSERT INTO departments (subcategory_id, name, price_threshold_percent) VALUES (?, ?, ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(
                        department.getSubcategoryId(),
                        department.getName(),
                        department.getPriceThresholdPercent()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<List<Department>> findBySubcategoryId(Long subcategoryId) {
        String sql = "SELECT id, subcategory_id, name, price_threshold_percent, created_at " +
                     "FROM departments WHERE subcategory_id = ? ORDER BY id";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(subcategoryId))
                .map(this::mapRows);
    }

    public Future<Optional<Department>> findById(Long id) {
        String sql = "SELECT id, subcategory_id, name, price_threshold_percent, created_at FROM departments WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(this::mapSingle);
    }

    public Future<Boolean> existsByNameAndSubcategoryId(String name, Long subcategoryId) {
        String sql = "SELECT COUNT(*) AS cnt FROM departments WHERE name = ? AND subcategory_id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(name, subcategoryId))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    private List<Department> mapRows(RowSet<Row> rows) {
        List<Department> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private Optional<Department> mapSingle(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        return Optional.of(mapRow(rows.iterator().next()));
    }

    private Department mapRow(Row row) {
        BigDecimal threshold = row.getNumeric("price_threshold_percent") != null
                ? row.getNumeric("price_threshold_percent").bigDecimalValue()
                : null;
        return Department.builder()
                .id(row.getLong("id"))
                .subcategoryId(row.getLong("subcategory_id"))
                .name(row.getString("name"))
                .priceThresholdPercent(threshold)
                .createdAt(row.getLocalDateTime("created_at"))
                .build();
    }
}
