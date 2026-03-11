package com.catalog.admin.config;

import io.vertx.config.ConfigRetriever;
import io.vertx.config.ConfigRetrieverOptions;
import io.vertx.config.ConfigStoreOptions;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AppConfig {

    private static final Logger log = LoggerFactory.getLogger(AppConfig.class);

    private JsonObject config;

    public Future<JsonObject> load(Vertx vertx) {
        ConfigStoreOptions fileStore = new ConfigStoreOptions()
                .setType("file")
                .setFormat("json")
                .setConfig(new JsonObject().put("path", "config.json"));

        ConfigStoreOptions envStore = new ConfigStoreOptions()
                .setType("env");

        ConfigRetrieverOptions options = new ConfigRetrieverOptions()
                .addStore(fileStore)
                .addStore(envStore);

        ConfigRetriever retriever = ConfigRetriever.create(vertx, options);

        return retriever.getConfig()
                .onSuccess(cfg -> {
                    this.config = cfg;
                    log.info("Configuration loaded successfully");
                })
                .onFailure(err -> log.error("Failed to load configuration", err));
    }

    public JsonObject getConfig() {
        return config;
    }

    public JsonObject getServerConfig() {
        return config.getJsonObject("server", new JsonObject());
    }

    public JsonObject getDatabaseConfig() {
        return config.getJsonObject("database", new JsonObject());
    }

    public JsonObject getJwtConfig() {
        return config.getJsonObject("jwt", new JsonObject());
    }

    public int getBcryptCost() {
        return config.getJsonObject("bcrypt", new JsonObject()).getInteger("cost", 12);
    }
}
