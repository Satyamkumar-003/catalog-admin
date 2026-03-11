package com.catalog.admin.controllers;

import com.catalog.admin.dto.product.CreateProductRequest;
import com.catalog.admin.dto.product.UpdateProductRequest;
import com.catalog.admin.services.ProductService;
import com.catalog.admin.utils.JsonUtils;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class ProductController extends BaseController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    public void create(RoutingContext ctx) {
        try {
            JsonObject body = requireBody(ctx);
            CreateProductRequest request = JsonUtils.fromJson(body, CreateProductRequest.class);
            Long userId = getUserId(ctx);

            productService.create(request, userId)
                    .onSuccess(response -> sendCreated(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void findAll(RoutingContext ctx) {
        productService.findAll()
                .onSuccess(list -> sendOk(ctx, list))
                .onFailure(err -> handleFailure(ctx, err));
    }

    public void findById(RoutingContext ctx) {
        try {
            Long id = getPathId(ctx, "id");

            productService.findById(id)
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
            UpdateProductRequest request = JsonUtils.fromJson(body, UpdateProductRequest.class);
            Long userId = getUserId(ctx);

            productService.update(id, request, userId)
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

            productService.delete(id, userId)
                    .onSuccess(v -> sendNoContent(ctx))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }
}
