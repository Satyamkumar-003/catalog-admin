package com.catalog.admin.controllers;

import com.catalog.admin.dto.department.CreateDepartmentRequest;
import com.catalog.admin.services.DepartmentService;
import com.catalog.admin.utils.JsonUtils;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class DepartmentController extends BaseController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    public void create(RoutingContext ctx) {
        try {
            JsonObject body = requireBody(ctx);
            CreateDepartmentRequest request = JsonUtils.fromJson(body, CreateDepartmentRequest.class);
            Long userId = getUserId(ctx);

            departmentService.create(request, userId)
                    .onSuccess(response -> sendCreated(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void findBySubcategoryId(RoutingContext ctx) {
        try {
            Long subcategoryId = getRequiredQueryLong(ctx, "subcategoryId");

            departmentService.findBySubcategoryId(subcategoryId)
                    .onSuccess(list -> sendOk(ctx, list))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }
}
