package com.catalog.admin.routes;

import com.catalog.admin.controllers.BulkUploadController;
import com.catalog.admin.security.JwtAuthHandler;
import com.catalog.admin.security.RoleAuthHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BulkUploadRouter {

    private static final Logger log = LoggerFactory.getLogger(BulkUploadRouter.class);

    private static final String[] WRITE_ROLES = {"ADMIN", "CATALOG_MANAGER"};
    private static final long MAX_UPLOAD_SIZE = 10 * 1024 * 1024; // 10 MB

    private final Vertx vertx;
    private final JwtAuthHandler jwtAuthHandler;
    private final BulkUploadController bulkUploadController;

    public BulkUploadRouter(Vertx vertx, JwtAuthHandler jwtAuthHandler,
                            BulkUploadController bulkUploadController) {
        this.vertx = vertx;
        this.jwtAuthHandler = jwtAuthHandler;
        this.bulkUploadController = bulkUploadController;
    }

    public Router create() {
        Router router = Router.router(vertx);

        router.route().handler(jwtAuthHandler);

        router.post("/products")
                .handler(BodyHandler.create()
                        .setUploadsDirectory("file-uploads")
                        .setBodyLimit(MAX_UPLOAD_SIZE)
                        .setHandleFileUploads(true))
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(bulkUploadController::uploadProducts);

        log.info("Bulk upload routes mounted");
        return router;
    }
}
