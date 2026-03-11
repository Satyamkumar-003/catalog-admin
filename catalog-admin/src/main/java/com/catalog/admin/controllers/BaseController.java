package com.catalog.admin.controllers;

import com.catalog.admin.common.ApiResponse;
import com.catalog.admin.common.AppException;
import com.catalog.admin.common.Constants;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseController {

    private static final Logger log = LoggerFactory.getLogger(BaseController.class);

    protected void sendOk(RoutingContext ctx, Object data) {
        ctx.response()
                .setStatusCode(200)
                .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                .end(JsonObject.mapFrom(ApiResponse.ok(data)).encode());
    }

    protected void sendOk(RoutingContext ctx, String message, Object data) {
        ctx.response()
                .setStatusCode(200)
                .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                .end(JsonObject.mapFrom(ApiResponse.ok(message, data)).encode());
    }

    protected void sendCreated(RoutingContext ctx, Object data) {
        ctx.response()
                .setStatusCode(201)
                .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                .end(JsonObject.mapFrom(ApiResponse.ok("Created successfully", data)).encode());
    }

    protected void sendNoContent(RoutingContext ctx) {
        ctx.response()
                .setStatusCode(204)
                .end();
    }

    protected void handleFailure(RoutingContext ctx, Throwable err) {
        if (err instanceof AppException appEx) {
            ctx.response()
                    .setStatusCode(appEx.getStatusCode())
                    .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                    .end(JsonObject.mapFrom(
                            ApiResponse.error(appEx.getMessage(), appEx.getErrorCode())).encode());
        } else {
            log.error("Unhandled error", err);
            ctx.response()
                    .setStatusCode(500)
                    .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                    .end(JsonObject.mapFrom(ApiResponse.error("Internal server error")).encode());
        }
    }

    protected Long getPathId(RoutingContext ctx, String param) {
        try {
            return Long.parseLong(ctx.pathParam(param));
        } catch (NumberFormatException e) {
            throw AppException.badRequest("Invalid " + param + " parameter");
        }
    }

    protected Long getRequiredQueryLong(RoutingContext ctx, String param) {
        String value = ctx.queryParams().get(param);
        if (value == null || value.isBlank()) {
            throw AppException.badRequest("Query parameter '" + param + "' is required");
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw AppException.badRequest("Invalid '" + param + "' query parameter");
        }
    }

    protected Long getUserId(RoutingContext ctx) {
        Long userId = ctx.get(Constants.CTX_USER_ID);
        return userId != null ? userId : 0L;
    }

    protected JsonObject requireBody(RoutingContext ctx) {
        JsonObject body = ctx.body().asJsonObject();
        if (body == null) {
            throw AppException.badRequest("Request body is required");
        }
        return body;
    }
}
