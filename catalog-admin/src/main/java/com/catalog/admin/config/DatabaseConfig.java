package com.catalog.admin.config;

import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.mysqlclient.MySQLConnectOptions;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.PoolOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);

    private MySQLPool pool;

    public MySQLPool createPool(Vertx vertx, JsonObject dbConfig) {
        MySQLConnectOptions connectOptions = new MySQLConnectOptions()
                .setHost(dbConfig.getString("host", "localhost"))
                .setPort(dbConfig.getInteger("port", 3306))
                .setDatabase(dbConfig.getString("database", "catalog_admin"))
                .setUser(dbConfig.getString("username", "root"))
                .setPassword(dbConfig.getString("password", ""))
                .setCharset(dbConfig.getString("charset", "utf8mb4"))
                .setConnectTimeout(dbConfig.getInteger("connectTimeout", 5000));

        JsonObject poolConfig = dbConfig.getJsonObject("pool", new JsonObject());
        PoolOptions poolOptions = new PoolOptions()
                .setMaxSize(poolConfig.getInteger("maxSize", 20))
                .setMaxWaitQueueSize(poolConfig.getInteger("maxWaitQueueSize", 100));

        pool = MySQLPool.pool(vertx, connectOptions, poolOptions);

        log.info("MySQL connection pool created [host={}, port={}, db={}, poolSize={}]",
                connectOptions.getHost(), connectOptions.getPort(),
                connectOptions.getDatabase(), poolOptions.getMaxSize());

        return pool;
    }

    public MySQLPool getPool() {
        return pool;
    }

    public void close() {
        if (pool != null) {
            pool.close();
            log.info("MySQL connection pool closed");
        }
    }
}
