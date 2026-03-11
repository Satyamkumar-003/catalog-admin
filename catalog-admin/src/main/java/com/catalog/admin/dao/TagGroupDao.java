package com.catalog.admin.dao;

import com.catalog.admin.model.TagGroup;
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

public class TagGroupDao {

    private static final Logger log = LoggerFactory.getLogger(TagGroupDao.class);

    private final MySQLPool pool;

    public TagGroupDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(TagGroup group) {
        String sql = "INSERT INTO tag_groups (name, slug) VALUES (?, ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(group.getName(), group.getSlug()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<List<TagGroup>> findAll() {
        String sql = "SELECT id, name, slug, created_at FROM tag_groups ORDER BY id";
        return pool.preparedQuery(sql)
                .execute(Tuple.tuple())
                .map(this::mapRows);
    }

    public Future<Optional<TagGroup>> findById(Long id) {
        String sql = "SELECT id, name, slug, created_at FROM tag_groups WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(this::mapSingle);
    }

    public Future<Boolean> existsBySlug(String slug) {
        String sql = "SELECT COUNT(*) AS cnt FROM tag_groups WHERE slug = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(slug))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    public Future<Integer> deleteById(Long id) {
        String sql = "DELETE FROM tag_groups WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(RowSet::rowCount);
    }

    private List<TagGroup> mapRows(RowSet<Row> rows) {
        List<TagGroup> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private Optional<TagGroup> mapSingle(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        return Optional.of(mapRow(rows.iterator().next()));
    }

    private TagGroup mapRow(Row row) {
        return TagGroup.builder()
                .id(row.getLong("id"))
                .name(row.getString("name"))
                .slug(row.getString("slug"))
                .createdAt(row.getLocalDateTime("created_at"))
                .build();
    }
}
