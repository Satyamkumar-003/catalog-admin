package com.catalog.admin.routes;

import com.catalog.admin.controllers.BrandController;
import com.catalog.admin.controllers.CategoryController;
import com.catalog.admin.controllers.DepartmentController;
import com.catalog.admin.controllers.SubcategoryController;
import com.catalog.admin.security.JwtAuthHandler;
import com.catalog.admin.security.RoleAuthHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mounts all /api/v1/catalog/* routes with role-based guards.
 *
 * ADMIN            → full access (CRUD + DELETE)
 * CATALOG_MANAGER  → create + update
 * VIEWER           → read only
 */
public class CatalogRouter {

    private static final Logger log = LoggerFactory.getLogger(CatalogRouter.class);

    private static final String[] WRITE_ROLES = {"ADMIN", "CATALOG_MANAGER"};
    private static final String[] READ_ROLES  = {"ADMIN", "CATALOG_MANAGER", "VIEWER"};
    private static final String[] DELETE_ROLES = {"ADMIN"};

    private final Vertx vertx;
    private final JwtAuthHandler jwtAuthHandler;
    private final CategoryController categoryController;
    private final SubcategoryController subcategoryController;
    private final DepartmentController departmentController;
    private final BrandController brandController;

    public CatalogRouter(Vertx vertx,
                         JwtAuthHandler jwtAuthHandler,
                         CategoryController categoryController,
                         SubcategoryController subcategoryController,
                         DepartmentController departmentController,
                         BrandController brandController) {
        this.vertx = vertx;
        this.jwtAuthHandler = jwtAuthHandler;
        this.categoryController = categoryController;
        this.subcategoryController = subcategoryController;
        this.departmentController = departmentController;
        this.brandController = brandController;
    }

    public Router create() {
        Router router = Router.router(vertx);

        router.route().handler(jwtAuthHandler);

        mountCategoryRoutes(router);
        mountSubcategoryRoutes(router);
        mountDepartmentRoutes(router);
        mountBrandRoutes(router);

        log.info("Catalog routes mounted");
        return router;
    }

    private void mountCategoryRoutes(Router router) {
        router.post("/categories")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(categoryController::create);

        router.get("/categories")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(categoryController::findAll);

        router.get("/categories/:id")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(categoryController::findById);

        router.put("/categories/:id")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(categoryController::update);

        router.delete("/categories/:id")
                .handler(RoleAuthHandler.requireRole(DELETE_ROLES))
                .handler(categoryController::delete);
    }

    private void mountSubcategoryRoutes(Router router) {
        router.post("/subcategories")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(subcategoryController::create);

        router.get("/subcategories")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(subcategoryController::findByCategoryId);
    }

    private void mountDepartmentRoutes(Router router) {
        router.post("/departments")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(departmentController::create);

        router.get("/departments")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(departmentController::findBySubcategoryId);
    }

    private void mountBrandRoutes(Router router) {
        router.post("/brands")
                .handler(RoleAuthHandler.requireRole(WRITE_ROLES))
                .handler(brandController::create);

        router.get("/brands")
                .handler(RoleAuthHandler.requireRole(READ_ROLES))
                .handler(brandController::findAll);
    }
}
