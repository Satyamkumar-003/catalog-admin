package com.catalog.admin.controllers;

import com.catalog.admin.dto.inventory.UpdateInventoryRequest;
import com.catalog.admin.services.InventoryService;
import com.catalog.admin.utils.JsonUtils;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class InventoryController extends BaseController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public void getBySkuId(RoutingContext ctx) {
        try {
            Long skuId = getPathId(ctx, "skuId");

            inventoryService.getBySkuId(skuId)
                    .onSuccess(response -> sendOk(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void updateQuantity(RoutingContext ctx) {
        try {
            Long skuId = getPathId(ctx, "skuId");
            JsonObject body = requireBody(ctx);
            UpdateInventoryRequest request = JsonUtils.fromJson(body, UpdateInventoryRequest.class);
            Long userId = getUserId(ctx);

            inventoryService.updateQuantity(skuId, request, userId)
                    .onSuccess(response -> sendOk(ctx, "Inventory updated", response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }
}
