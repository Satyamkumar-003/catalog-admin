package com.catalog.admin.services;

import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;
import io.vertx.mysqlclient.MySQLPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

public class HealthService {

    private static final Logger log = LoggerFactory.getLogger(HealthService.class);

    private final MySQLPool pool;

    public HealthService(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<JsonObject> checkHealth() {
        return pool.query("SELECT 1")
                .execute()
                .map(rows -> new JsonObject()
                        .put("status", "UP")
                        .put("service", "catalog-admin")
                        .put("database", "UP")
                        .put("timestamp", Instant.now().toString()))
                .otherwise(err -> {
                    log.warn("Database health check failed", err);
                    return new JsonObject()
                            .put("status", "DEGRADED")
                            .put("service", "catalog-admin")
                            .put("database", "DOWN")
                            .put("timestamp", Instant.now().toString());
                });
    }
}
