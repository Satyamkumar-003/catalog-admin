package com.catalog.admin.routes;

import com.catalog.admin.common.ApiResponse;
import com.catalog.admin.common.AppException;
import com.catalog.admin.common.Constants;
import com.catalog.admin.controllers.AuthController;
import com.catalog.admin.controllers.HealthController;
import com.catalog.admin.security.JwtAuthHandler;
import com.catalog.admin.security.RoleAuthHandler;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.CorsHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RouterConfig {

    private static final Logger log = LoggerFactory.getLogger(RouterConfig.class);

    private final Vertx vertx;
    private final HealthController healthController;
    private final AuthController authController;
    private final JwtAuthHandler jwtAuthHandler;
    private final CatalogRouter catalogRouter;
    private final ProductRouter productRouter;
    private final SkuRouter skuRouter;
    private final InventoryRouter inventoryRouter;
    private final TagRouter tagRouter;
    private final BulkUploadRouter bulkUploadRouter;
    private final AuditRouter auditRouter;

    public RouterConfig(Vertx vertx,
                        HealthController healthController,
                        AuthController authController,
                        JwtAuthHandler jwtAuthHandler,
                        CatalogRouter catalogRouter,
                        ProductRouter productRouter,
                        SkuRouter skuRouter,
                        InventoryRouter inventoryRouter,
                        TagRouter tagRouter,
                        BulkUploadRouter bulkUploadRouter,
                        AuditRouter auditRouter) {
        this.vertx = vertx;
        this.healthController = healthController;
        this.authController = authController;
        this.jwtAuthHandler = jwtAuthHandler;
        this.catalogRouter = catalogRouter;
        this.productRouter = productRouter;
        this.skuRouter = skuRouter;
        this.inventoryRouter = inventoryRouter;
        this.tagRouter = tagRouter;
        this.bulkUploadRouter = bulkUploadRouter;
        this.auditRouter = auditRouter;
    }

    public Router buildRouter() {
        Router router = Router.router(vertx);

        configureGlobalHandlers(router);
        configurePublicRoutes(router);
        configureProtectedRoutes(router);
        configureCatalogRoutes(router);
        configureProductRoutes(router);
        configureSkuRoutes(router);
        configureInventoryRoutes(router);
        configureTagRoutes(router);
        configureBulkUploadRoutes(router);
        configureAuditRoutes(router);
        configureErrorHandler(router);

        log.info("Router configured successfully");
        return router;
    }

    private void configureGlobalHandlers(Router router) {
        router.route().handler(BodyHandler.create().setBodyLimit(1024 * 1024));

        router.route().handler(CorsHandler.create()
                .addOrigin("*")
                .allowedMethod(io.vertx.core.http.HttpMethod.GET)
                .allowedMethod(io.vertx.core.http.HttpMethod.POST)
                .allowedMethod(io.vertx.core.http.HttpMethod.PUT)
                .allowedMethod(io.vertx.core.http.HttpMethod.DELETE)
                .allowedMethod(io.vertx.core.http.HttpMethod.OPTIONS)
                .allowedHeader("Content-Type")
                .allowedHeader("Authorization")
                .allowedHeader("Accept"));

        router.route().handler(ctx -> {
            ctx.response().putHeader("X-Content-Type-Options", "nosniff");
            ctx.response().putHeader("X-Frame-Options", "DENY");
            ctx.response().putHeader("Referrer-Policy", "strict-origin-when-cross-origin");
            ctx.next();
        });
    }

    private void configurePublicRoutes(Router router) {
        router.get(Constants.API_PREFIX + "/health")
                .handler(healthController::healthCheck);

        router.post(Constants.API_PREFIX + "/auth/login")
                .handler(authController::login);
    }

    private void configureProtectedRoutes(Router router) {
        Router protectedRouter = Router.router(vertx);
        protectedRouter.route().handler(jwtAuthHandler);

        protectedRouter.get("/me")
                .handler(ctx -> {
                    JsonObject userInfo = new JsonObject()
                            .put("userId", ctx.<Long>get(Constants.CTX_USER_ID))
                            .put("username", ctx.<String>get(Constants.CTX_USERNAME))
                            .put("roles", ctx.get(Constants.CTX_ROLES));

                    ctx.response()
                            .setStatusCode(200)
                            .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                            .end(JsonObject.mapFrom(ApiResponse.ok(userInfo)).encode());
                });

        protectedRouter.get("/admin/ping")
                .handler(RoleAuthHandler.requireRole("ADMIN"))
                .handler(ctx -> ctx.response()
                        .setStatusCode(200)
                        .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                        .end(JsonObject.mapFrom(ApiResponse.ok("pong - admin access verified")).encode()));

        router.route(Constants.API_PREFIX + "/secured/*")
                .subRouter(protectedRouter);
    }

    private void configureCatalogRoutes(Router router) {
        router.mountSubRouter(Constants.API_PREFIX + "/catalog", catalogRouter.create());
    }

    private void configureProductRoutes(Router router) {
        router.mountSubRouter(Constants.API_PREFIX + "/products", productRouter.create());
    }

    private void configureSkuRoutes(Router router) {
        router.mountSubRouter(Constants.API_PREFIX + "/skus", skuRouter.create());
    }

    private void configureInventoryRoutes(Router router) {
        router.mountSubRouter(Constants.API_PREFIX + "/inventory", inventoryRouter.create());
    }

    private void configureTagRoutes(Router router) {
        router.mountSubRouter(Constants.API_PREFIX + "/tags", tagRouter.create());
    }

    private void configureBulkUploadRoutes(Router router) {
        router.mountSubRouter(Constants.API_PREFIX + "/bulk", bulkUploadRouter.create());
    }

    private void configureAuditRoutes(Router router) {
        router.mountSubRouter(Constants.API_PREFIX + "/audit", auditRouter.create());
    }

    private void configureErrorHandler(Router router) {
        router.route().failureHandler(ctx -> {
            Throwable failure = ctx.failure();
            int statusCode = ctx.statusCode();

            if (failure instanceof AppException appEx) {
                statusCode = appEx.getStatusCode();
                ctx.response()
                        .setStatusCode(statusCode)
                        .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                        .end(JsonObject.mapFrom(
                                ApiResponse.error(appEx.getMessage(), appEx.getErrorCode())).encode());
            } else if (statusCode == 404) {
                ctx.response()
                        .setStatusCode(404)
                        .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                        .end(JsonObject.mapFrom(ApiResponse.error("Resource not found", "NOT_FOUND")).encode());
            } else {
                log.error("Unhandled failure on path: {}", ctx.request().path(), failure);
                ctx.response()
                        .setStatusCode(statusCode > 0 ? statusCode : 500)
                        .putHeader("Content-Type", Constants.CONTENT_TYPE_JSON)
                        .end(JsonObject.mapFrom(ApiResponse.error("Internal server error")).encode());
            }
        });
    }
}
