package com.catalog.admin.routes;

import com.catalog.admin.controllers.ProductController;
import com.catalog.admin.security.JwtAuthHandler;
import com.catalog.admin.security.RoleAuthHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mounts all /api/v1/products/* routes with role-based guards.
 *
 * ADMIN            → full access (CRUD + DELETE)
 * CATALOG_MANAGER  → create + update
 * VIEWER           → read only
 */
public class ProductRouter {

    private static final Logger log = LoggerFactory.getLogger(ProductRouter.class);

    private static final String[] WRITE_ROLES  = {"ADMIN", "CATALOG_MANAGER"};
    private static final String[] READ_ROLES   = {"ADMIN", "CATALOG_MANAGER", "VIEWER"};
    private static final String[] DELETE_ROLES  = {"ADMIN"};

    private final Vertx vertx;
    private final JwtAuthHandler jwtAuthHandler;
    private final ProductController productController;

    public ProductRouter(Vertx vertx,
                         JwtAuthHandler jwtAuthHandler,
                         ProductController productController) {
        this.vertx = vertx;
        this.jwtAuthHandler = jwtAuthHandler;
        this.productController = productController;
    }

    public Router create() {
        Router router = Router.router(vertx);

        router.route().handler(jwtAuthHandler);

        router.post("/")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(productController::create);

        router.get("/")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(productController::findAll);

        router.get("/:id")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(productController::findById);

        router.put("/:id")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(productController::update);

        router.delete("/:id")
                .handler(RoleAuthHandler.requireRole(DELETE_ROLES))
                .handler(productController::delete);

        log.info("Product routes mounted");
        return router;
    }
}
