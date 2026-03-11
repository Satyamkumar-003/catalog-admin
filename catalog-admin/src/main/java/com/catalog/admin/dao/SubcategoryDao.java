package com.catalog.admin.dao;

import com.catalog.admin.model.Subcategory;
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

public class SubcategoryDao {

    private static final Logger log = LoggerFactory.getLogger(SubcategoryDao.class);

    private final MySQLPool pool;

    public SubcategoryDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(Subcategory subcategory) {
        String sql = "INSERT INTO subcategories (category_id, name, description) VALUES (?, ?, ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(subcategory.getCategoryId(), subcategory.getName(), subcategory.getDescription()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<List<Subcategory>> findByCategoryId(Long categoryId) {
        String sql = "SELECT id, category_id, name, description, created_at FROM subcategories WHERE category_id = ? ORDER BY id";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(categoryId))
                .map(this::mapRows);
    }

    public Future<Optional<Subcategory>> findById(Long id) {
        String sql = "SELECT id, category_id, name, description, created_at FROM subcategories WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(this::mapSingle);
    }

    public Future<Boolean> existsByNameAndCategoryId(String name, Long categoryId) {
        String sql = "SELECT COUNT(*) AS cnt FROM subcategories WHERE name = ? AND category_id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(name, categoryId))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    private List<Subcategory> mapRows(RowSet<Row> rows) {
        List<Subcategory> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private Optional<Subcategory> mapSingle(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        return Optional.of(mapRow(rows.iterator().next()));
    }

    private Subcategory mapRow(Row row) {
        return Subcategory.builder()
                .id(row.getLong("id"))
                .categoryId(row.getLong("category_id"))
                .name(row.getString("name"))
                .description(row.getString("description"))
                .createdAt(row.getLocalDateTime("created_at"))
                .build();
    }
}
