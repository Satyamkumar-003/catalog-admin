package com.catalog.admin.routes;

import com.catalog.admin.controllers.SkuController;
import com.catalog.admin.security.JwtAuthHandler;
import com.catalog.admin.security.RoleAuthHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkuRouter {

    private static final Logger log = LoggerFactory.getLogger(SkuRouter.class);

    private static final String[] WRITE_ROLES  = {"ADMIN", "CATALOG_MANAGER"};
    private static final String[] READ_ROLES   = {"ADMIN", "CATALOG_MANAGER", "VIEWER"};
    private static final String[] DELETE_ROLES  = {"ADMIN"};

    private final Vertx vertx;
    private final JwtAuthHandler jwtAuthHandler;
    private final SkuController skuController;

    public SkuRouter(Vertx vertx, JwtAuthHandler jwtAuthHandler, SkuController skuController) {
        this.vertx = vertx;
        this.jwtAuthHandler = jwtAuthHandler;
        this.skuController = skuController;
    }

    public Router create() {
        Router router = Router.router(vertx);

        router.route().handler(jwtAuthHandler);

        router.post("/")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(skuController::create);

        router.get("/")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(skuController::findByProductId);

        router.get("/:id")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(skuController::findById);

        router.put("/:id")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(skuController::update);

        router.delete("/:id")
                .handler(RoleAuthHandler.requireRole(DELETE_ROLES))
                .handler(skuController::delete);

        log.info("SKU routes mounted");
        return router;
    }
}
