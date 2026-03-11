package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dao.SkuDao;
import com.catalog.admin.dao.SkuInventoryDao;
import com.catalog.admin.dto.inventory.InventoryResponse;
import com.catalog.admin.dto.inventory.UpdateInventoryRequest;
import com.catalog.admin.model.SkuInventory;
import io.vertx.core.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
    private static final String ENTITY_TYPE = "INVENTORY";
    private static final int LOW_STOCK_THRESHOLD = 10;

    private final SkuInventoryDao inventoryDao;
    private final SkuDao skuDao;
    private final AuditService auditService;

    public InventoryService(SkuInventoryDao inventoryDao, SkuDao skuDao,
                            AuditService auditService) {
        this.inventoryDao = inventoryDao;
        this.skuDao = skuDao;
        this.auditService = auditService;
    }

    public Future<InventoryResponse> getBySkuId(Long skuId) {
        return skuDao.findById(skuId)
                .compose(skuOpt -> {
                    if (skuOpt.isEmpty()) {
                        return Future.failedFuture(
                                AppException.notFound("SKU not found with id: " + skuId));
                    }
                    return inventoryDao.findBySkuId(skuId)
                            .map(invOpt -> invOpt.map(this::toResponse)
                                    .orElseThrow(() -> AppException.notFound(
                                            "Inventory not found for SKU id: " + skuId)));
                });
    }

    public Future<InventoryResponse> updateQuantity(Long skuId, UpdateInventoryRequest request,
                                                    Long userId) {
        if (request.getQuantity() == null) {
            throw AppException.badRequest("quantity is required");
        }
        if (request.getQuantity() < 0) {
            throw AppException.badRequest("Inventory quantity cannot be negative");
        }

        return skuDao.findById(skuId)
                .compose(skuOpt -> {
                    if (skuOpt.isEmpty()) {
                        return Future.failedFuture(
                                AppException.notFound("SKU not found with id: " + skuId));
                    }

                    return inventoryDao.findBySkuId(skuId)
                            .compose(existingOpt -> {
                                Object oldValue = existingOpt.orElse(null);

                                return inventoryDao.upsert(skuId, request.getQuantity())
                                        .compose(v -> inventoryDao.findBySkuId(skuId))
                                        .map(updatedOpt -> {
                                            SkuInventory updated = updatedOpt.orElseThrow(() ->
                                                    AppException.internal(
                                                            "Failed to retrieve updated inventory"));
                                            auditService.logAction(userId, ENTITY_TYPE, skuId,
                                                    "UPDATE", oldValue, updated);

                                            if (updated.getQuantity() < LOW_STOCK_THRESHOLD) {
                                                log.warn("LOW STOCK ALERT | skuId={} | quantity={}",
                                                        skuId, updated.getQuantity());
                                            }

                                            return toResponse(updated);
                                        });
                            });
                });
    }

    private InventoryResponse toResponse(SkuInventory inv) {
        return InventoryResponse.builder()
                .id(inv.getId())
                .skuId(inv.getSkuId())
                .quantity(inv.getQuantity())
                .lowStock(inv.getQuantity() < LOW_STOCK_THRESHOLD)
                .lastUpdated(inv.getLastUpdated() != null ? inv.getLastUpdated().toString() : null)
                .build();
    }
}
