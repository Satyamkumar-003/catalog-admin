package com.catalog.admin.verticles;

import com.catalog.admin.config.AppConfig;
import com.catalog.admin.di.ServiceModule;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InitVerticle extends AbstractVerticle {

    private static final Logger log = LoggerFactory.getLogger(InitVerticle.class);

    private ServiceModule serviceModule;

    @Override
    public void start(Promise<Void> startPromise) {
        AppConfig appConfig = new AppConfig();

        appConfig.load(vertx)
                .compose(cfg -> {
                    serviceModule = new ServiceModule(vertx, appConfig);
                    serviceModule.initialize();

                    Router router = serviceModule.buildRouter();
                    return startHttpServer(router, appConfig.getServerConfig());
                })
                .onSuccess(server -> {
                    log.info("HTTP server started on port {}", server.actualPort());
                    startPromise.complete();
                })
                .onFailure(err -> {
                    log.error("Failed to start InitVerticle", err);
                    startPromise.fail(err);
                });
    }

    private Future<HttpServer> startHttpServer(Router router, JsonObject serverConfig) {
        String host = serverConfig.getString("host", "0.0.0.0");
        int port = serverConfig.getInteger("port", 8080);

        HttpServerOptions options = new HttpServerOptions()
                .setHost(host)
                .setPort(port)
                .setCompressionSupported(true)
                .setIdleTimeout(60);

        return vertx.createHttpServer(options)
                .requestHandler(router)
                .listen()
                .onSuccess(s -> log.info("Listening on {}:{}", host, s.actualPort()));
    }

    @Override
    public void stop(Promise<Void> stopPromise) {
        log.info("Shutting down InitVerticle...");
        if (serviceModule != null) {
            serviceModule.shutdown();
        }
        stopPromise.complete();
    }
}
