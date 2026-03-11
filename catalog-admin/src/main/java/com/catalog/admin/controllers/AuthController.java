package com.catalog.admin.controllers;

import com.catalog.admin.common.ApiResponse;
import com.catalog.admin.common.AppException;
import com.catalog.admin.common.Constants;
import com.catalog.admin.dto.LoginRequest;
import com.catalog.admin.services.AuthService;
import com.catalog.admin.utils.JsonUtils;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public void login(RoutingContext ctx) {
        try {
            JsonObject body = ctx.body().asJsonObject();
            if (body == null) {
                throw AppException.badRequest("Request body is required");
            }

            LoginRequest request = JsonUtils.fromJson(body, LoginRequest.class);

            authService.login(request)
                    .onSuccess(response -> ctx.response()
                            .setStatusCode(200)
                            .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                            .end(JsonObject.mapFrom(ApiResponse.ok("Login successful", response)).encode()))
                    .onFailure(err -> handleError(ctx, err));
        } catch (AppException e) {
            handleError(ctx, e);
        } catch (Exception e) {
            log.error("Unexpected error during login", e);
            handleError(ctx, AppException.internal("An unexpected error occurred"));
        }
    }

    private void handleError(RoutingContext ctx, Throwable err) {
        if (err instanceof AppException appEx) {
            ctx.response()
                    .setStatusCode(appEx.getStatusCode())
                    .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                    .end(JsonObject.mapFrom(ApiResponse.error(appEx.getMessage(), appEx.getErrorCode())).encode());
        } else {
            log.error("Unhandled error in AuthController", err);
            ctx.response()
                    .setStatusCode(500)
                    .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                    .end(JsonObject.mapFrom(ApiResponse.error("Internal server error")).encode());
        }
    }
}
