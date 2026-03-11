package com.catalog.admin.dao;

import com.catalog.admin.model.Brand;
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

public class BrandDao {

    private static final Logger log = LoggerFactory.getLogger(BrandDao.class);

    private final MySQLPool pool;

    public BrandDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(Brand brand) {
        String sql = "INSERT INTO brands (name) VALUES (?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(brand.getName()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<List<Brand>> findAll() {
        String sql = "SELECT id, name, created_at FROM brands ORDER BY name";
        return pool.preparedQuery(sql)
                .execute(Tuple.tuple())
                .map(this::mapRows);
    }

    public Future<Optional<Brand>> findById(Long id) {
        String sql = "SELECT id, name, created_at FROM brands WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(this::mapSingle);
    }

    public Future<Boolean> existsByName(String name) {
        String sql = "SELECT COUNT(*) AS cnt FROM brands WHERE name = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(name))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    private List<Brand> mapRows(RowSet<Row> rows) {
        List<Brand> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private Optional<Brand> mapSingle(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        return Optional.of(mapRow(rows.iterator().next()));
    }

    private Brand mapRow(Row row) {
        return Brand.builder()
                .id(row.getLong("id"))
                .name(row.getString("name"))
                .createdAt(row.getLocalDateTime("created_at"))
                .build();
    }
}
