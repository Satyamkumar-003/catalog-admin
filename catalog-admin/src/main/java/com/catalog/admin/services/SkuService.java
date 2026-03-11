package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dao.ProductDao;
import com.catalog.admin.dao.SkuDao;
import com.catalog.admin.dao.SkuInventoryDao;
import com.catalog.admin.dto.sku.CreateSkuRequest;
import com.catalog.admin.dto.sku.SkuResponse;
import com.catalog.admin.dto.sku.UpdateSkuRequest;
import com.catalog.admin.model.Product;
import com.catalog.admin.model.Sku;
import com.catalog.admin.model.SkuInventory;
import com.catalog.admin.utils.ValidationUtils;
import io.vertx.core.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class SkuService {

    private static final Logger log = LoggerFactory.getLogger(SkuService.class);
    private static final String ENTITY_TYPE = "SKU";

    private final SkuDao skuDao;
    private final ProductDao productDao;
    private final SkuInventoryDao inventoryDao;
    private final AuditService auditService;

    public SkuService(SkuDao skuDao, ProductDao productDao,
                      SkuInventoryDao inventoryDao, AuditService auditService) {
        this.skuDao = skuDao;
        this.productDao = productDao;
        this.inventoryDao = inventoryDao;
        this.auditService = auditService;
    }

    public Future<SkuResponse> create(CreateSkuRequest request, Long userId) {
        ValidationUtils.requireNonBlank(request.getSkuCode(), "skuCode");

        if (request.getProductId() == null) {
            throw AppException.badRequest("productId is required");
        }
        if (request.getSellingPrice() == null) {
            throw AppException.badRequest("sellingPrice is required");
        }

        String status = request.getStatus() != null ? request.getStatus() : "ACTIVE";

        return productDao.findById(request.getProductId())
                .compose(productOpt -> {
                    if (productOpt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound(
                                "Product not found with id: " + request.getProductId()));
                    }

                    Product product = productOpt.get();
                    validateSellingPrice(request.getSellingPrice(), product.getThresholdPrice());

                    return skuDao.existsBySkuCode(request.getSkuCode())
                            .compose(exists -> {
                                if (exists) {
                                    return Future.failedFuture(AppException.conflict(
                                            "SKU with code '" + request.getSkuCode() + "' already exists"));
                                }

                                Sku sku = Sku.builder()
                                        .productId(request.getProductId())
                                        .skuCode(request.getSkuCode().trim())
                                        .sellingPrice(request.getSellingPrice())
                                        .status(status)
                                        .build();

                                return skuDao.insert(sku)
                                        .compose(id -> initializeInventory(id)
                                                .compose(v -> skuDao.findById(id)))
                                        .map(opt -> {
                                            Sku created = opt.orElseThrow(() ->
                                                    AppException.internal("Failed to retrieve created SKU"));
                                            auditService.logAction(userId, ENTITY_TYPE, created.getId(),
                                                    "CREATE", null, created);
                                            return toResponse(created);
                                        });
                            });
                });
    }

    public Future<List<SkuResponse>> findByProductId(Long productId) {
        return skuDao.findByProductId(productId)
                .map(list -> list.stream()
                        .map(this::toResponse)
                        .collect(Collectors.toList()));
    }

    public Future<SkuResponse> findById(Long id) {
        return skuDao.findById(id)
                .map(opt -> opt.map(this::toResponse)
                        .orElseThrow(() -> AppException.notFound("SKU not found with id: " + id)));
    }

    public Future<SkuResponse> update(Long id, UpdateSkuRequest request, Long userId) {
        return skuDao.findById(id)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(
                                AppException.notFound("SKU not found with id: " + id));
                    }

                    Sku existing = opt.get();

                    Long newProductId = request.getProductId() != null
                            ? request.getProductId() : existing.getProductId();
                    String newSkuCode = request.getSkuCode() != null
                            ? request.getSkuCode().trim() : existing.getSkuCode();
                    BigDecimal newSellingPrice = request.getSellingPrice() != null
                            ? request.getSellingPrice() : existing.getSellingPrice();
                    String newStatus = request.getStatus() != null
                            ? request.getStatus() : existing.getStatus();

                    return productDao.findById(newProductId)
                            .compose(productOpt -> {
                                if (productOpt.isEmpty()) {
                                    return Future.failedFuture(AppException.notFound(
                                            "Product not found with id: " + newProductId));
                                }

                                Product product = productOpt.get();
                                validateSellingPrice(newSellingPrice, product.getThresholdPrice());

                                Future<Boolean> codeCheck = !newSkuCode.equals(existing.getSkuCode())
                                        ? skuDao.existsBySkuCodeExcludingId(newSkuCode, id)
                                        : Future.succeededFuture(false);

                                return codeCheck.compose(codeExists -> {
                                    if (codeExists) {
                                        return Future.failedFuture(AppException.conflict(
                                                "SKU with code '" + newSkuCode + "' already exists"));
                                    }

                                    Sku updated = Sku.builder()
                                            .productId(newProductId)
                                            .skuCode(newSkuCode)
                                            .sellingPrice(newSellingPrice)
                                            .status(newStatus)
                                            .build();

                                    return skuDao.update(id, updated)
                                            .compose(rc -> skuDao.findById(id)
                                                    .map(updatedOpt -> {
                                                        Sku result = updatedOpt.orElseThrow(() ->
                                                                AppException.internal(
                                                                        "Failed to retrieve updated SKU"));
                                                        auditService.logAction(userId, ENTITY_TYPE, id,
                                                                "UPDATE", existing, result);
                                                        return toResponse(result);
                                                    }));
                                });
                            });
                });
    }

    public Future<Void> delete(Long id, Long userId) {
        return skuDao.findById(id)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(
                                AppException.notFound("SKU not found with id: " + id));
                    }
                    Sku existing = opt.get();
                    return skuDao.deleteById(id)
                            .map(rc -> {
                                auditService.logAction(userId, ENTITY_TYPE, id,
                                        "DELETE", existing, null);
                                return null;
                            });
                });
    }

    private void validateSellingPrice(BigDecimal sellingPrice, BigDecimal thresholdPrice) {
        if (sellingPrice.compareTo(thresholdPrice) < 0) {
            throw AppException.badRequest(
                    "Selling price cannot be lower than product threshold price");
        }
    }

    private Future<Void> initializeInventory(Long skuId) {
        SkuInventory inv = SkuInventory.builder()
                .skuId(skuId)
                .quantity(0)
                .build();
        return inventoryDao.insert(inv).mapEmpty();
    }

    private SkuResponse toResponse(Sku s) {
        return SkuResponse.builder()
                .id(s.getId())
                .productId(s.getProductId())
                .skuCode(s.getSkuCode())
                .sellingPrice(s.getSellingPrice())
                .status(s.getStatus())
                .createdAt(s.getCreatedAt() != null ? s.getCreatedAt().toString() : null)
                .updatedAt(s.getUpdatedAt() != null ? s.getUpdatedAt().toString() : null)
                .build();
    }
}
