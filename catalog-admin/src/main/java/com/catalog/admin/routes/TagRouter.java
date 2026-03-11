package com.catalog.admin.routes;

import com.catalog.admin.controllers.TagController;
import com.catalog.admin.security.JwtAuthHandler;
import com.catalog.admin.security.RoleAuthHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mounts all /api/v1/tags/* routes with role-based guards.
 *
 * ADMIN            → full access
 * CATALOG_MANAGER  → create + map
 * VIEWER           → read only
 */
public class TagRouter {

    private static final Logger log = LoggerFactory.getLogger(TagRouter.class);

    private static final String[] WRITE_ROLES  = {"ADMIN", "CATALOG_MANAGER"};
    private static final String[] READ_ROLES   = {"ADMIN", "CATALOG_MANAGER", "VIEWER"};
    private static final String[] DELETE_ROLES  = {"ADMIN"};

    private final Vertx vertx;
    private final JwtAuthHandler jwtAuthHandler;
    private final TagController tagController;

    public TagRouter(Vertx vertx, JwtAuthHandler jwtAuthHandler, TagController tagController) {
        this.vertx = vertx;
        this.jwtAuthHandler = jwtAuthHandler;
        this.tagController = tagController;
    }

    public Router create() {
        Router router = Router.router(vertx);

        router.route().handler(jwtAuthHandler);

        mountGroupRoutes(router);
        mountValueRoutes(router);
        mountMappingRoutes(router);
        mountFilterRoutes(router);

        log.info("Tag routes mounted");
        return router;
    }

    private void mountGroupRoutes(Router router) {
        router.post("/groups")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(tagController::createGroup);

        router.get("/groups")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(tagController::findAllGroups);

        router.delete("/groups/:id")
                .handler(RoleAuthHandler.requireRole(DELETE_ROLES))
                .handler(tagController::deleteGroup);
    }

    private void mountValueRoutes(Router router) {
        router.post("/values")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(tagController::createValue);

        router.get("/values")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(tagController::findValuesByGroupId);

        router.delete("/values/:id")
                .handler(RoleAuthHandler.requireRole(DELETE_ROLES))
                .handler(tagController::deleteValue);
    }

    private void mountMappingRoutes(Router router) {
        router.post("/map")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(tagController::mapSkuTags);
    }

    private void mountFilterRoutes(Router router) {
        router.get("/skus")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(tagController::findSkusByTagValueSlug);
    }
}
