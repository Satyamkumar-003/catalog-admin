package com.catalog.admin.controllers;

import com.catalog.admin.common.ApiResponse;
import com.catalog.admin.common.Constants;
import com.catalog.admin.services.HealthService;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    public void healthCheck(RoutingContext ctx) {
        healthService.checkHealth()
                .onSuccess(health -> ctx.response()
                        .setStatusCode(200)
                        .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                        .end(JsonObject.mapFrom(ApiResponse.ok("Service is healthy", health)).encode()))
                .onFailure(err -> {
                    log.error("Health check failed", err);
                    ctx.response()
                            .setStatusCode(503)
                            .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                            .end(JsonObject.mapFrom(ApiResponse.error("Service unavailable")).encode());
                });
    }
}
