package com.catalog.admin.di;

import com.catalog.admin.config.AppConfig;
import com.catalog.admin.config.DatabaseConfig;
import com.catalog.admin.config.JwtConfig;
import com.catalog.admin.controllers.AuditController;
import com.catalog.admin.controllers.AuthController;
import com.catalog.admin.controllers.BrandController;
import com.catalog.admin.controllers.BulkUploadController;
import com.catalog.admin.controllers.CategoryController;
import com.catalog.admin.controllers.DepartmentController;
import com.catalog.admin.controllers.HealthController;
import com.catalog.admin.controllers.InventoryController;
import com.catalog.admin.controllers.ProductController;
import com.catalog.admin.controllers.SkuController;
import com.catalog.admin.controllers.SubcategoryController;
import com.catalog.admin.controllers.TagController;
import com.catalog.admin.dao.AuditLogDao;
import com.catalog.admin.dao.BrandDao;
import com.catalog.admin.dao.CategoryDao;
import com.catalog.admin.dao.DepartmentDao;
import com.catalog.admin.dao.ProductDao;
import com.catalog.admin.dao.ProductVersionDao;
import com.catalog.admin.dao.RoleDao;
import com.catalog.admin.dao.SkuDao;
import com.catalog.admin.dao.SkuInventoryDao;
import com.catalog.admin.dao.SkuTagMappingDao;
import com.catalog.admin.dao.SubcategoryDao;
import com.catalog.admin.dao.TagGroupDao;
import com.catalog.admin.dao.TagValueDao;
import com.catalog.admin.dao.UserDao;
import com.catalog.admin.routes.AuditRouter;
import com.catalog.admin.routes.BulkUploadRouter;
import com.catalog.admin.routes.CatalogRouter;
import com.catalog.admin.routes.InventoryRouter;
import com.catalog.admin.routes.ProductRouter;
import com.catalog.admin.routes.RouterConfig;
import com.catalog.admin.routes.SkuRouter;
import com.catalog.admin.routes.TagRouter;
import com.catalog.admin.security.JwtAuthHandler;
import com.catalog.admin.services.AuditService;
import com.catalog.admin.services.AuthService;
import com.catalog.admin.services.BulkUploadService;
import com.catalog.admin.services.BrandService;
import com.catalog.admin.services.CategoryService;
import com.catalog.admin.services.DepartmentService;
import com.catalog.admin.services.HealthService;
import com.catalog.admin.services.InventoryService;
import com.catalog.admin.services.ProductService;
import com.catalog.admin.services.SkuService;
import com.catalog.admin.services.SubcategoryService;
import com.catalog.admin.services.TagService;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import io.vertx.mysqlclient.MySQLPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Manual dependency injection module that wires all components together.
 * Provides a single point of configuration for the entire application graph.
 */
public class ServiceModule {

    private static final Logger log = LoggerFactory.getLogger(ServiceModule.class);

    private final Vertx vertx;
    private final AppConfig appConfig;

    private DatabaseConfig databaseConfig;
    private JwtConfig jwtConfig;

    private MySQLPool mysqlPool;

    // Auth DAOs
    private UserDao userDao;
    private RoleDao roleDao;

    // Catalog DAOs
    private CategoryDao categoryDao;
    private SubcategoryDao subcategoryDao;
    private DepartmentDao departmentDao;
    private BrandDao brandDao;

    // Product DAOs
    private ProductDao productDao;
    private ProductVersionDao productVersionDao;

    // SKU & Inventory DAOs
    private SkuDao skuDao;
    private SkuInventoryDao skuInventoryDao;

    // Audit DAO
    private AuditLogDao auditLogDao;

    // Tag DAOs
    private TagGroupDao tagGroupDao;
    private TagValueDao tagValueDao;
    private SkuTagMappingDao skuTagMappingDao;

    // Services
    private AuditService auditService;
    private AuthService authService;
    private HealthService healthService;
    private CategoryService categoryService;
    private SubcategoryService subcategoryService;
    private DepartmentService departmentService;
    private BrandService brandService;
    private ProductService productService;
    private SkuService skuService;
    private InventoryService inventoryService;
    private TagService tagService;
    private BulkUploadService bulkUploadService;

    // Controllers
    private AuthController authController;
    private HealthController healthController;
    private CategoryController categoryController;
    private SubcategoryController subcategoryController;
    private DepartmentController departmentController;
    private BrandController brandController;
    private ProductController productController;
    private SkuController skuController;
    private InventoryController inventoryController;
    private TagController tagController;
    private BulkUploadController bulkUploadController;
    private AuditController auditController;

    // Infrastructure
    private JwtAuthHandler jwtAuthHandler;
    private RouterConfig routerConfig;
    private CatalogRouter catalogRouter;
    private ProductRouter productRouter;
    private SkuRouter skuRouter;
    private InventoryRouter inventoryRouter;
    private TagRouter tagRouter;
    private BulkUploadRouter bulkUploadRouter;
    private AuditRouter auditRouter;

    public ServiceModule(Vertx vertx, AppConfig appConfig) {
        this.vertx = vertx;
        this.appConfig = appConfig;
    }

    public void initialize() {
        log.info("Initializing service module...");

        // Infrastructure
        databaseConfig = new DatabaseConfig();
        mysqlPool = databaseConfig.createPool(vertx, appConfig.getDatabaseConfig());

        jwtConfig = new JwtConfig();
        jwtConfig.create(vertx, appConfig.getJwtConfig());

        jwtAuthHandler = new JwtAuthHandler(jwtConfig.getJwtAuth());

        // Auth DAOs
        userDao = new UserDao(mysqlPool);
        roleDao = new RoleDao(mysqlPool);

        // Catalog DAOs
        categoryDao = new CategoryDao(mysqlPool);
        subcategoryDao = new SubcategoryDao(mysqlPool);
        departmentDao = new DepartmentDao(mysqlPool);
        brandDao = new BrandDao(mysqlPool);

        // Product DAOs
        productDao = new ProductDao(mysqlPool);
        productVersionDao = new ProductVersionDao(mysqlPool);

        // SKU & Inventory DAOs
        skuDao = new SkuDao(mysqlPool);
        skuInventoryDao = new SkuInventoryDao(mysqlPool);

        // Audit DAO
        auditLogDao = new AuditLogDao(mysqlPool);

        // Tag DAOs
        tagGroupDao = new TagGroupDao(mysqlPool);
        tagValueDao = new TagValueDao(mysqlPool);
        skuTagMappingDao = new SkuTagMappingDao(mysqlPool);

        // Services
        auditService = new AuditService(auditLogDao);
        authService = new AuthService(userDao, roleDao, jwtConfig);
        healthService = new HealthService(mysqlPool);
        categoryService = new CategoryService(categoryDao, auditService);
        subcategoryService = new SubcategoryService(subcategoryDao, categoryDao, auditService);
        departmentService = new DepartmentService(departmentDao, subcategoryDao, auditService);
        brandService = new BrandService(brandDao, auditService);
        productService = new ProductService(productDao, productVersionDao,
                departmentDao, brandDao, auditService);
        skuService = new SkuService(skuDao, productDao, skuInventoryDao, auditService);
        inventoryService = new InventoryService(skuInventoryDao, skuDao, auditService);
        tagService = new TagService(tagGroupDao, tagValueDao, skuTagMappingDao, skuDao, auditService);
        bulkUploadService = new BulkUploadService(mysqlPool, auditService);

        // Controllers
        authController = new AuthController(authService);
        healthController = new HealthController(healthService);
        categoryController = new CategoryController(categoryService);
        subcategoryController = new SubcategoryController(subcategoryService);
        departmentController = new DepartmentController(departmentService);
        brandController = new BrandController(brandService);
        productController = new ProductController(productService);
        skuController = new SkuController(skuService);
        inventoryController = new InventoryController(inventoryService);
        tagController = new TagController(tagService);
        bulkUploadController = new BulkUploadController(bulkUploadService, vertx);
        auditController = new AuditController(auditService);

        // Routers
        catalogRouter = new CatalogRouter(vertx, jwtAuthHandler,
                categoryController, subcategoryController, departmentController, brandController);
        productRouter = new ProductRouter(vertx, jwtAuthHandler, productController);
        skuRouter = new SkuRouter(vertx, jwtAuthHandler, skuController);
        inventoryRouter = new InventoryRouter(vertx, jwtAuthHandler, inventoryController);
        tagRouter = new TagRouter(vertx, jwtAuthHandler, tagController);
        bulkUploadRouter = new BulkUploadRouter(vertx, jwtAuthHandler, bulkUploadController);
        auditRouter = new AuditRouter(vertx, jwtAuthHandler, auditController);
        routerConfig = new RouterConfig(vertx, healthController, authController,
                jwtAuthHandler, catalogRouter, productRouter, skuRouter, inventoryRouter,
                tagRouter, bulkUploadRouter, auditRouter);

        log.info("Service module initialized successfully");
    }

    public Router buildRouter() {
        return routerConfig.buildRouter();
    }

    public DatabaseConfig getDatabaseConfig() {
        return databaseConfig;
    }

    public void shutdown() {
        if (databaseConfig != null) {
            databaseConfig.close();
        }
        log.info("Service module shut down");
    }
}
