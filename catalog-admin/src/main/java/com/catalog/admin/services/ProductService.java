package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dao.BrandDao;
import com.catalog.admin.dao.DepartmentDao;
import com.catalog.admin.dao.ProductDao;
import com.catalog.admin.dao.ProductVersionDao;
import com.catalog.admin.dto.product.CreateProductRequest;
import com.catalog.admin.dto.product.ProductResponse;
import com.catalog.admin.dto.product.UpdateProductRequest;
import com.catalog.admin.model.Product;
import com.catalog.admin.model.ProductVersion;
import com.catalog.admin.utils.ValidationUtils;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private static final String ENTITY_TYPE = "PRODUCT";

    private final ProductDao productDao;
    private final ProductVersionDao productVersionDao;
    private final DepartmentDao departmentDao;
    private final BrandDao brandDao;
    private final AuditService auditService;

    public ProductService(ProductDao productDao,
                          ProductVersionDao productVersionDao,
                          DepartmentDao departmentDao,
                          BrandDao brandDao,
                          AuditService auditService) {
        this.productDao = productDao;
        this.productVersionDao = productVersionDao;
        this.departmentDao = departmentDao;
        this.brandDao = brandDao;
        this.auditService = auditService;
    }

    public Future<ProductResponse> create(CreateProductRequest request, Long userId) {
        ValidationUtils.requireNonBlank(request.getName(), "name");

        if (request.getDepartmentId() == null) {
            throw AppException.badRequest("departmentId is required");
        }
        if (request.getBrandId() == null) {
            throw AppException.badRequest("brandId is required");
        }
        if (request.getBasePrice() == null) {
            throw AppException.badRequest("basePrice is required");
        }
        if (request.getThresholdPrice() == null) {
            throw AppException.badRequest("thresholdPrice is required");
        }

        validateThreshold(request.getBasePrice(), request.getThresholdPrice());

        String status = request.getStatus() != null ? request.getStatus() : "ACTIVE";

        return validateForeignKeys(request.getDepartmentId(), request.getBrandId())
                .compose(v -> {
                    Product product = Product.builder()
                            .departmentId(request.getDepartmentId())
                            .brandId(request.getBrandId())
                            .name(request.getName().trim())
                            .description(request.getDescription())
                            .basePrice(request.getBasePrice())
                            .thresholdPrice(request.getThresholdPrice())
                            .status(status)
                            .build();

                    return productDao.insert(product)
                            .compose(id -> productDao.findById(id)
                                    .map(opt -> {
                                        Product created = opt.orElseThrow(() ->
                                                AppException.internal("Failed to retrieve created product"));
                                        auditService.logAction(userId, ENTITY_TYPE, id,
                                                "CREATE", null, created);
                                        return toResponse(created);
                                    }));
                });
    }

    public Future<List<ProductResponse>> findAll() {
        return productDao.findAll()
                .map(products -> products.stream()
                        .map(this::toResponse)
                        .collect(Collectors.toList()));
    }

    public Future<ProductResponse> findById(Long id) {
        return productDao.findById(id)
                .map(opt -> opt.map(this::toResponse)
                        .orElseThrow(() -> AppException.notFound("Product not found with id: " + id)));
    }

    public Future<ProductResponse> update(Long id, UpdateProductRequest request, Long userId) {
        return productDao.findById(id)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(
                                AppException.notFound("Product not found with id: " + id));
                    }

                    Product existing = opt.get();

                    Long newDeptId = request.getDepartmentId() != null
                            ? request.getDepartmentId() : existing.getDepartmentId();
                    Long newBrandId = request.getBrandId() != null
                            ? request.getBrandId() : existing.getBrandId();
                    String newName = request.getName() != null
                            ? request.getName().trim() : existing.getName();
                    String newDesc = request.getDescription() != null
                            ? request.getDescription() : existing.getDescription();
                    BigDecimal newBasePrice = request.getBasePrice() != null
                            ? request.getBasePrice() : existing.getBasePrice();
                    BigDecimal newThresholdPrice = request.getThresholdPrice() != null
                            ? request.getThresholdPrice() : existing.getThresholdPrice();
                    String newStatus = request.getStatus() != null
                            ? request.getStatus() : existing.getStatus();

                    validateThreshold(newBasePrice, newThresholdPrice);

                    return validateForeignKeys(newDeptId, newBrandId)
                            .compose(v -> saveVersion(existing, userId))
                            .compose(versionId -> {
                                Product updated = Product.builder()
                                        .departmentId(newDeptId)
                                        .brandId(newBrandId)
                                        .name(newName)
                                        .description(newDesc)
                                        .basePrice(newBasePrice)
                                        .thresholdPrice(newThresholdPrice)
                                        .status(newStatus)
                                        .build();

                                return productDao.update(id, updated)
                                        .compose(rowCount -> productDao.findById(id)
                                                .map(updatedOpt -> {
                                                    Product result = updatedOpt.orElseThrow(() ->
                                                            AppException.internal(
                                                                    "Failed to retrieve updated product"));
                                                    auditService.logAction(userId, ENTITY_TYPE, id,
                                                            "UPDATE", existing, result);
                                                    return toResponse(result);
                                                }));
                            });
                });
    }

    public Future<Void> delete(Long id, Long userId) {
        return productDao.findById(id)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(
                                AppException.notFound("Product not found with id: " + id));
                    }
                    Product existing = opt.get();
                    return productDao.deleteById(id)
                            .map(rowCount -> {
                                auditService.logAction(userId, ENTITY_TYPE, id,
                                        "DELETE", existing, null);
                                return null;
                            });
                });
    }

    private void validateThreshold(BigDecimal basePrice, BigDecimal thresholdPrice) {
        if (basePrice.compareTo(thresholdPrice) < 0) {
            throw AppException.badRequest(
                    "Base price cannot be lower than threshold price");
        }
    }

    private Future<Void> validateForeignKeys(Long departmentId, Long brandId) {
        Future<Void> deptCheck = departmentDao.findById(departmentId)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound(
                                "Department not found with id: " + departmentId));
                    }
                    return Future.succeededFuture();
                });

        Future<Void> brandCheck = brandDao.findById(brandId)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound(
                                "Brand not found with id: " + brandId));
                    }
                    return Future.succeededFuture();
                });

        return Future.all(deptCheck, brandCheck).mapEmpty();
    }

    private Future<Long> saveVersion(Product existing, Long userId) {
        JsonObject snapshot = JsonObject.mapFrom(existing);
        ProductVersion version = ProductVersion.builder()
                .productId(existing.getId())
                .oldData(snapshot.encode())
                .changedBy(userId)
                .build();
        return productVersionDao.insert(version);
    }

    private ProductResponse toResponse(Product p) {
        return ProductResponse.builder()
                .id(p.getId())
                .departmentId(p.getDepartmentId())
                .brandId(p.getBrandId())
                .name(p.getName())
                .description(p.getDescription())
                .basePrice(p.getBasePrice())
                .thresholdPrice(p.getThresholdPrice())
                .status(p.getStatus())
                .createdAt(p.getCreatedAt() != null ? p.getCreatedAt().toString() : null)
                .updatedAt(p.getUpdatedAt() != null ? p.getUpdatedAt().toString() : null)
                .build();
    }
}
