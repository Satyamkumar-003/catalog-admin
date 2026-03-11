package com.catalog.admin.dao;

import com.catalog.admin.model.TagValue;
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

public class TagValueDao {

    private static final Logger log = LoggerFactory.getLogger(TagValueDao.class);

    private final MySQLPool pool;

    public TagValueDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(TagValue value) {
        String sql = "INSERT INTO tag_values (tag_group_id, name, slug) VALUES (?, ?, ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(value.getTagGroupId(), value.getName(), value.getSlug()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<List<TagValue>> findByGroupId(Long groupId) {
        String sql = "SELECT id, tag_group_id, name, slug, created_at FROM tag_values WHERE tag_group_id = ? ORDER BY id";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(groupId))
                .map(this::mapRows);
    }

    public Future<Optional<TagValue>> findById(Long id) {
        String sql = "SELECT id, tag_group_id, name, slug, created_at FROM tag_values WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(this::mapSingle);
    }

    public Future<Optional<TagValue>> findBySlug(String slug) {
        String sql = "SELECT id, tag_group_id, name, slug, created_at FROM tag_values WHERE slug = ? LIMIT 1";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(slug))
                .map(this::mapSingle);
    }

    public Future<Boolean> existsBySlugAndGroupId(String slug, Long groupId) {
        String sql = "SELECT COUNT(*) AS cnt FROM tag_values WHERE slug = ? AND tag_group_id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(slug, groupId))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    public Future<Integer> deleteById(Long id) {
        String sql = "DELETE FROM tag_values WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(RowSet::rowCount);
    }

    private List<TagValue> mapRows(RowSet<Row> rows) {
        List<TagValue> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private Optional<TagValue> mapSingle(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        return Optional.of(mapRow(rows.iterator().next()));
    }

    private TagValue mapRow(Row row) {
        return TagValue.builder()
                .id(row.getLong("id"))
                .tagGroupId(row.getLong("tag_group_id"))
                .name(row.getString("name"))
                .slug(row.getString("slug"))
                .createdAt(row.getLocalDateTime("created_at"))
                .build();
    }
}
