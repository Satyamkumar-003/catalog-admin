package com.catalog.admin.routes;

import com.catalog.admin.controllers.AuditController;
import com.catalog.admin.security.JwtAuthHandler;
import com.catalog.admin.security.RoleAuthHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuditRouter {

    private static final Logger log = LoggerFactory.getLogger(AuditRouter.class);

    private static final String[] ADMIN_ONLY = {"ADMIN"};

    private final Vertx vertx;
    private final JwtAuthHandler jwtAuthHandler;
    private final AuditController auditController;

    public AuditRouter(Vertx vertx, JwtAuthHandler jwtAuthHandler,
                       AuditController auditController) {
        this.vertx = vertx;
        this.jwtAuthHandler = jwtAuthHandler;
        this.auditController = auditController;
    }

    public Router create() {
        Router router = Router.router(vertx);

        router.route().handler(jwtAuthHandler);

        router.get("/")
                .handler(RoleAuthHandler.requireRole(ADMIN_ONLY))
                .handler(auditController::findLogs);

        log.info("Audit routes mounted");
        return router;
    }
}
