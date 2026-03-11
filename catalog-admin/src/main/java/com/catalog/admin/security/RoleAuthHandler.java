package com.catalog.admin.security;

import com.catalog.admin.common.ApiResponse;
import com.catalog.admin.common.Constants;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

public class RoleAuthHandler implements Handler<RoutingContext> {

    private static final Logger log = LoggerFactory.getLogger(RoleAuthHandler.class);

    private final List<String> requiredRoles;

    public RoleAuthHandler(String... roles) {
        this.requiredRoles = Arrays.asList(roles);
    }

    public static RoleAuthHandler requireRole(String... roles) {
        return new RoleAuthHandler(roles);
    }

    @Override
    public void handle(RoutingContext ctx) {
        JsonArray userRoles = ctx.get(Constants.CTX_ROLES);

        if (userRoles == null) {
            sendForbidden(ctx);
            return;
        }

        boolean hasRole = requiredRoles.stream()
                .anyMatch(required -> userRoles.stream()
                        .anyMatch(ur -> required.equals(ur)));

        if (!hasRole) {
            log.debug("Access denied for user '{}'. Required roles: {}, User roles: {}",
                    ctx.get(Constants.CTX_USERNAME), requiredRoles, userRoles);
            sendForbidden(ctx);
            return;
        }

        ctx.next();
    }

    private void sendForbidden(RoutingContext ctx) {
        ctx.response()
                .setStatusCode(403)
                .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                .end(JsonObject.mapFrom(ApiResponse.error("Insufficient permissions", "FORBIDDEN")).encode());
    }
}
