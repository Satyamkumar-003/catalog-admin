package com.catalog.admin.controllers;

import com.catalog.admin.dto.category.CreateCategoryRequest;
import com.catalog.admin.dto.category.UpdateCategoryRequest;
import com.catalog.admin.services.CategoryService;
import com.catalog.admin.utils.JsonUtils;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class CategoryController extends BaseController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    public void create(RoutingContext ctx) {
        try {
            JsonObject body = requireBody(ctx);
            CreateCategoryRequest request = JsonUtils.fromJson(body, CreateCategoryRequest.class);
            Long userId = getUserId(ctx);

            categoryService.create(request, userId)
                    .onSuccess(response -> sendCreated(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void findAll(RoutingContext ctx) {
        categoryService.findAll()
                .onSuccess(list -> sendOk(ctx, list))
                .onFailure(err -> handleFailure(ctx, err));
    }

    public void findById(RoutingContext ctx) {
        try {
            Long id = getPathId(ctx, "id");

            categoryService.findById(id)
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
            UpdateCategoryRequest request = JsonUtils.fromJson(body, UpdateCategoryRequest.class);
            Long userId = getUserId(ctx);

            categoryService.update(id, request, userId)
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

            categoryService.delete(id, userId)
                    .onSuccess(v -> sendNoContent(ctx))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }
}
