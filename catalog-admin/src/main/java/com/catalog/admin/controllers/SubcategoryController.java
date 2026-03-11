package com.catalog.admin.controllers;

import com.catalog.admin.dto.subcategory.CreateSubcategoryRequest;
import com.catalog.admin.services.SubcategoryService;
import com.catalog.admin.utils.JsonUtils;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class SubcategoryController extends BaseController {

    private final SubcategoryService subcategoryService;

    public SubcategoryController(SubcategoryService subcategoryService) {
        this.subcategoryService = subcategoryService;
    }

    public void create(RoutingContext ctx) {
        try {
            JsonObject body = requireBody(ctx);
            CreateSubcategoryRequest request = JsonUtils.fromJson(body, CreateSubcategoryRequest.class);
            Long userId = getUserId(ctx);

            subcategoryService.create(request, userId)
                    .onSuccess(response -> sendCreated(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void findByCategoryId(RoutingContext ctx) {
        try {
            Long categoryId = getRequiredQueryLong(ctx, "categoryId");

            subcategoryService.findByCategoryId(categoryId)
                    .onSuccess(list -> sendOk(ctx, list))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }
}
