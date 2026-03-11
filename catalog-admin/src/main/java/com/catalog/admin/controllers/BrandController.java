package com.catalog.admin.controllers;

import com.catalog.admin.dto.brand.CreateBrandRequest;
import com.catalog.admin.services.BrandService;
import com.catalog.admin.utils.JsonUtils;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class BrandController extends BaseController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    public void create(RoutingContext ctx) {
        try {
            JsonObject body = requireBody(ctx);
            CreateBrandRequest request = JsonUtils.fromJson(body, CreateBrandRequest.class);
            Long userId = getUserId(ctx);

            brandService.create(request, userId)
                    .onSuccess(response -> sendCreated(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void findAll(RoutingContext ctx) {
        brandService.findAll()
                .onSuccess(list -> sendOk(ctx, list))
                .onFailure(err -> handleFailure(ctx, err));
    }
}
