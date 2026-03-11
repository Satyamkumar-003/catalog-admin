package com.catalog.admin.security;

import com.catalog.admin.common.ApiResponse;
import com.catalog.admin.common.Constants;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.jwt.JWTAuth;
import io.vertx.ext.web.RoutingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JwtAuthHandler implements Handler<RoutingContext> {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthHandler.class);

    private final JWTAuth jwtAuth;

    public JwtAuthHandler(JWTAuth jwtAuth) {
        this.jwtAuth = jwtAuth;
    }

    @Override
    public void handle(RoutingContext ctx) {
        String authHeader = ctx.request().getHeader(Constants.HEADER_AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith(Constants.BEARER_PREFIX)) {
            sendUnauthorized(ctx, "Missing or invalid Authorization header");
            return;
        }

        String token = authHeader.substring(Constants.BEARER_PREFIX.length());

        jwtAuth.authenticate(new JsonObject().put("token", token))
                .onSuccess(user -> {
                    JsonObject principal = user.principal();
                    ctx.put(Constants.CTX_USER_ID, principal.getLong(Constants.CLAIM_USER_ID));
                    ctx.put(Constants.CTX_USERNAME, principal.getString(Constants.CLAIM_USERNAME));
                    ctx.put(Constants.CTX_ROLES, principal.getJsonArray(Constants.CLAIM_ROLES));
                    ctx.setUser(user);
                    ctx.next();
                })
                .onFailure(err -> {
                    log.debug("JWT validation failed: {}", err.getMessage());
                    sendUnauthorized(ctx, "Invalid or expired token");
                });
    }

    private void sendUnauthorized(RoutingContext ctx, String message) {
        ctx.response()
                .setStatusCode(401)
                .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                .end(JsonObject.mapFrom(ApiResponse.error(message, "UNAUTHORIZED")).encode());
    }
}
