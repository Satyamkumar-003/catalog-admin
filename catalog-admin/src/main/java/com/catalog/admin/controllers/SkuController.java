package com.catalog.admin.controllers;

import com.catalog.admin.dto.sku.CreateSkuRequest;
import com.catalog.admin.dto.sku.UpdateSkuRequest;
import com.catalog.admin.services.SkuService;
import com.catalog.admin.utils.JsonUtils;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class SkuController extends BaseController {

    private final SkuService skuService;

    public SkuController(SkuService skuService) {
        this.skuService = skuService;
    }

    public void create(RoutingContext ctx) {
        try {
            JsonObject body = requireBody(ctx);
            CreateSkuRequest request = JsonUtils.fromJson(body, CreateSkuRequest.class);
            Long userId = getUserId(ctx);

            skuService.create(request, userId)
                    .onSuccess(response -> sendCreated(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void findByProductId(RoutingContext ctx) {
        try {
            Long productId = getRequiredQueryLong(ctx, "productId");

            skuService.findByProductId(productId)
                    .onSuccess(list -> sendOk(ctx, list))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void findById(RoutingContext ctx) {
        try {
            Long id = getPathId(ctx, "id");

            skuService.findById(id)
                    .onSuccess(response -> sendOk(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void update(RoutingContext ctx) {
        try {
            Long id = getPathId(ctx, "id");
            JsonObject body = requireBody(ctx);
            UpdateSkuRequest request = JsonUtils.fromJson(body, UpdateSkuRequest.class);
            Long userId = getUserId(ctx);

            skuService.update(id, request, userId)
                    .onSuccess(response -> sendOk(ctx, "Updated successfully", response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void delete(RoutingContext ctx) {
        try {
            Long id = getPathId(ctx, "id");
            Long userId = getUserId(ctx);

            skuService.delete(id, userId)
                    .onSuccess(v -> sendNoContent(ctx))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }
}
