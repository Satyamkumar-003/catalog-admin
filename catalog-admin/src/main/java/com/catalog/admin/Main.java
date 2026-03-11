package com.catalog.admin;

import com.catalog.admin.verticles.InitVerticle;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;
import io.vertx.core.VertxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        VertxOptions vertxOptions = new VertxOptions()
                .setWorkerPoolSize(20)
                .setEventLoopPoolSize(Runtime.getRuntime().availableProcessors());

        Vertx vertx = Vertx.vertx(vertxOptions);

        DeploymentOptions deploymentOptions = new DeploymentOptions();

        vertx.deployVerticle(new InitVerticle(), deploymentOptions)
                .onSuccess(id -> log.info("catalog-admin started successfully. Deployment ID: {}", id))
                .onFailure(err -> {
                    log.error("Failed to start catalog-admin", err);
                    vertx.close();
                    System.exit(1);
                });
    }
}
