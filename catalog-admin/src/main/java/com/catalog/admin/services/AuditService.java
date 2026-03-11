package com.catalog.admin.services;

import com.catalog.admin.dao.AuditLogDao;
import com.catalog.admin.dto.audit.AuditLogResponse;
import com.catalog.admin.model.AuditLog;
import io.vertx.core.Future;
import io.vertx.core.json.Json;
import io.vertx.core.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Persists audit entries asynchronously via fire-and-forget.
 * Failures are logged but never propagated to the business flow.
 */
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    private static final int DEFAULT_LIMIT = 50;
    private static final int MAX_LIMIT = 200;

    private final AuditLogDao auditLogDao;

    public AuditService(AuditLogDao auditLogDao) {
        this.auditLogDao = auditLogDao;
    }

    /**
     * Fire-and-forget audit insert. Serialises objects to JSON, inserts
     * asynchronously, and silently logs any insertion errors.
     */
    public void logAction(Long userId, String entityType, Long entityId,
                          String action, Object oldValue, Object newValue) {
        try {
            String oldJson = toJson(oldValue);
            String newJson = toJson(newValue);

            AuditLog entry = AuditLog.builder()
                    .userId(userId)
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .oldValue(oldJson)
                    .newValue(newJson)
                    .build();

            auditLogDao.insert(entry)
                    .onSuccess(v -> log.debug("AUDIT | userId={} | entity={} | entityId={} | action={}",
                            userId, entityType, entityId, action))
                    .onFailure(err -> log.error("Failed to persist audit entry: userId={} entity={} entityId={} action={}",
                            userId, entityType, entityId, action, err));
        } catch (Exception e) {
            log.error("Failed to build audit entry: userId={} entity={} entityId={} action={}",
                    userId, entityType, entityId, action, e);
        }
    }

    public Future<List<AuditLogResponse>> findLogs(String entityType, Long userId,
                                                    Integer limit, Integer offset) {
        int safeLimit = (limit != null && limit > 0) ? Math.min(limit, MAX_LIMIT) : DEFAULT_LIMIT;
        int safeOffset = (offset != null && offset >= 0) ? offset : 0;

        return auditLogDao.findByFilters(entityType, userId, safeLimit, safeOffset)
                .map(logs -> logs.stream()
                        .map(this::toResponse)
                        .collect(Collectors.toList()));
    }

    private AuditLogResponse toResponse(AuditLog a) {
        return AuditLogResponse.builder()
                .id(a.getId())
                .userId(a.getUserId())
                .entityType(a.getEntityType())
                .entityId(a.getEntityId())
                .action(a.getAction())
                .oldValue(parseJsonSafe(a.getOldValue()))
                .newValue(parseJsonSafe(a.getNewValue()))
                .createdAt(a.getCreatedAt() != null ? a.getCreatedAt().toString() : null)
                .build();
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String s) {
            return s;
        }
        try {
            return JsonObject.mapFrom(value).encode();
        } catch (Exception e) {
            try {
                return Json.encode(value);
            } catch (Exception ex) {
                return null;
            }
        }
    }

    /**
     * Attempts to parse a stored JSON string back into a structured object
     * for the API response. Falls back to the raw string on failure.
     */
    private Object parseJsonSafe(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            if (json.startsWith("{")) {
                return new JsonObject(json).getMap();
            }
            return json;
        } catch (Exception e) {
            return json;
        }
    }
}
