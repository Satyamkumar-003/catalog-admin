package com.catalog.admin.controllers;

import com.catalog.admin.services.AuditService;
import io.vertx.ext.web.RoutingContext;

public class AuditController extends BaseController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    public void findLogs(RoutingContext ctx) {
        try {
            String entityType = ctx.queryParams().get("entityType");
            String userIdParam = ctx.queryParams().get("userId");
            String limitParam = ctx.queryParams().get("limit");
            String offsetParam = ctx.queryParams().get("offset");

            Long userId = parseOptionalLong(userIdParam);
            Integer limit = parseOptionalInt(limitParam);
            Integer offset = parseOptionalInt(offsetParam);

            auditService.findLogs(entityType, userId, limit, offset)
                    .onSuccess(logs -> sendOk(ctx, logs))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    private Long parseOptionalLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseOptionalInt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
