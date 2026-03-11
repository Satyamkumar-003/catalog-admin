package com.catalog.admin.config;

import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.JWTOptions;
import io.vertx.ext.auth.PubSecKeyOptions;
import io.vertx.ext.auth.jwt.JWTAuth;
import io.vertx.ext.auth.jwt.JWTAuthOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JwtConfig {

    private static final Logger log = LoggerFactory.getLogger(JwtConfig.class);

    private JWTAuth jwtAuth;
    private JWTOptions jwtOptions;
    private int expiresInMinutes;

    public JWTAuth create(Vertx vertx, JsonObject jwtConfig) {
        String algorithm = jwtConfig.getString("algorithm", "HS256");
        String secret = jwtConfig.getString("secret");
        String issuer = jwtConfig.getString("issuer", "catalog-admin");
        this.expiresInMinutes = jwtConfig.getInteger("expiresInMinutes", 60);

        JWTAuthOptions authOptions = new JWTAuthOptions()
                .addPubSecKey(new PubSecKeyOptions()
                        .setAlgorithm(algorithm)
                        .setBuffer(secret));

        jwtAuth = JWTAuth.create(vertx, authOptions);

        jwtOptions = new JWTOptions()
                .setAlgorithm(algorithm)
                .setIssuer(issuer)
                .setExpiresInMinutes(expiresInMinutes);

        log.info("JWT authentication configured [algorithm={}, issuer={}, expiresIn={}min]",
                algorithm, issuer, expiresInMinutes);

        return jwtAuth;
    }

    public JWTAuth getJwtAuth() {
        return jwtAuth;
    }

    public JWTOptions getJwtOptions() {
        return jwtOptions;
    }

    public int getExpiresInMinutes() {
        return expiresInMinutes;
    }
}
