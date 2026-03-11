package com.catalog.admin.dao;

import com.catalog.admin.model.AuditLog;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class AuditLogDao {

    private static final Logger log = LoggerFactory.getLogger(AuditLogDao.class);

    private final MySQLPool pool;

    public AuditLogDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Void> insert(AuditLog entry) {
        String sql = "INSERT INTO audit_logs (user_id, entity_type, entity_id, action, " +
                     "old_value, new_value) VALUES (?, ?, ?, ?, ?, ?)";
        Object oldVal = toJsonObject(entry.getOldValue());
        Object newVal = toJsonObject(entry.getNewValue());
        return pool.preparedQuery(sql)
                .execute(Tuple.of(
                        entry.getUserId(),
                        entry.getEntityType(),
                        entry.getEntityId(),
                        entry.getAction(),
                        oldVal,
                        newVal))
                .mapEmpty();
    }

    private Object toJsonObject(String jsonStr) {
        if (jsonStr == null || jsonStr.isBlank()) {
            return null;
        }
        try {
            return new JsonObject(jsonStr);
        } catch (Exception e) {
            return null;
        }
    }

    public Future<List<AuditLog>> findByFilters(String entityType, Long userId, int limit, int offset) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, user_id, entity_type, entity_id, action, " +
                "old_value, new_value, created_at FROM audit_logs WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (entityType != null && !entityType.isBlank()) {
            sql.append(" AND entity_type = ?");
            params.add(entityType.trim());
        }
        if (userId != null) {
            sql.append(" AND user_id = ?");
            params.add(userId);
        }

        sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        Tuple tuple = Tuple.tuple();
        for (Object p : params) {
            tuple.addValue(p);
        }

        return pool.preparedQuery(sql.toString())
                .execute(tuple)
                .map(this::mapRows);
    }

    private List<AuditLog> mapRows(RowSet<Row> rows) {
        List<AuditLog> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private AuditLog mapRow(Row row) {
        return AuditLog.builder()
                .id(row.getLong("id"))
                .userId(row.getLong("user_id"))
                .entityType(row.getString("entity_type"))
                .entityId(row.getLong("entity_id"))
                .action(row.getString("action"))
                .oldValue(row.getString("old_value"))
                .newValue(row.getString("new_value"))
                .createdAt(row.getLocalDateTime("created_at"))
                .build();
    }
}
