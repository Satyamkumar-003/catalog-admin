package com.catalog.admin.dao;

import com.catalog.admin.model.Category;
import io.vertx.core.Future;
import io.vertx.mysqlclient.MySQLClient;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDao {

    private static final Logger log = LoggerFactory.getLogger(CategoryDao.class);

    private final MySQLPool pool;

    public CategoryDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(Category category) {
        String sql = "INSERT INTO categories (name, description, status) VALUES (?, ?, ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(category.getName(), category.getDescription(), category.getStatus()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<List<Category>> findAll() {
        String sql = "SELECT id, name, description, status, created_at, updated_at FROM categories ORDER BY id";
        return pool.preparedQuery(sql)
                .execute(Tuple.tuple())
                .map(this::mapRows);
    }

    public Future<Optional<Category>> findById(Long id) {
        String sql = "SELECT id, name, description, status, created_at, updated_at FROM categories WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(this::mapSingle);
    }

    public Future<Boolean> existsByName(String name) {
        String sql = "SELECT COUNT(*) AS cnt FROM categories WHERE name = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(name))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    public Future<Boolean> existsByNameExcludingId(String name, Long excludeId) {
        String sql = "SELECT COUNT(*) AS cnt FROM categories WHERE name = ? AND id != ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(name, excludeId))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    public Future<Integer> update(Long id, Category category) {
        String sql = "UPDATE categories SET name = ?, description = ?, status = ? WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(category.getName(), category.getDescription(), category.getStatus(), id))
                .map(RowSet::rowCount);
    }

    public Future<Integer> deleteById(Long id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(RowSet::rowCount);
    }

    private List<Category> mapRows(RowSet<Row> rows) {
        List<Category> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private Optional<Category> mapSingle(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        return Optional.of(mapRow(rows.iterator().next()));
    }

    private Category mapRow(Row row) {
        return Category.builder()
                .id(row.getLong("id"))
                .name(row.getString("name"))
                .description(row.getString("description"))
                .status(row.getString("status"))
                .createdAt(row.getLocalDateTime("created_at"))
                .updatedAt(row.getLocalDateTime("updated_at"))
                .build();
    }
}
