package com.catalog.admin.routes;

import com.catalog.admin.controllers.InventoryController;
import com.catalog.admin.security.JwtAuthHandler;
import com.catalog.admin.security.RoleAuthHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InventoryRouter {

    private static final Logger log = LoggerFactory.getLogger(InventoryRouter.class);

    private static final String[] WRITE_ROLES = {"ADMIN", "CATALOG_MANAGER"};
    private static final String[] READ_ROLES  = {"ADMIN", "CATALOG_MANAGER", "VIEWER"};

    private final Vertx vertx;
    private final JwtAuthHandler jwtAuthHandler;
    private final InventoryController inventoryController;

    public InventoryRouter(Vertx vertx, JwtAuthHandler jwtAuthHandler,
                           InventoryController inventoryController) {
        this.vertx = vertx;
        this.jwtAuthHandler = jwtAuthHandler;
        this.inventoryController = inventoryController;
    }

    public Router create() {
        Router router = Router.router(vertx);

        router.route().handler(jwtAuthHandler);

        router.get("/:skuId")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(inventoryController::getBySkuId);

        router.put("/:skuId")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(inventoryController::updateQuantity);

        log.info("Inventory routes mounted");
        return router;
    }
}
