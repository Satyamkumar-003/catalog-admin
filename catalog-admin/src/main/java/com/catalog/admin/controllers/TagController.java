package com.catalog.admin.controllers;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dto.tag.CreateTagGroupRequest;
import com.catalog.admin.dto.tag.CreateTagValueRequest;
import com.catalog.admin.dto.tag.MapSkuTagsRequest;
import com.catalog.admin.services.TagService;
import com.catalog.admin.utils.JsonUtils;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class TagController extends BaseController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    // ---- Tag Groups ----

    public void createGroup(RoutingContext ctx) {
        try {
            JsonObject body = requireBody(ctx);
            CreateTagGroupRequest request = JsonUtils.fromJson(body, CreateTagGroupRequest.class);
            Long userId = getUserId(ctx);

            tagService.createGroup(request, userId)
                    .onSuccess(response -> sendCreated(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void findAllGroups(RoutingContext ctx) {
        tagService.findAllGroups()
                .onSuccess(list -> sendOk(ctx, list))
                .onFailure(err -> handleFailure(ctx, err));
    }

    public void deleteGroup(RoutingContext ctx) {
        try {
            Long id = getPathId(ctx, "id");
            Long userId = getUserId(ctx);

            tagService.deleteGroup(id, userId)
                    .onSuccess(v -> sendNoContent(ctx))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    // ---- Tag Values ----

    public void createValue(RoutingContext ctx) {
        try {
            JsonObject body = requireBody(ctx);
            CreateTagValueRequest request = JsonUtils.fromJson(body, CreateTagValueRequest.class);
            Long userId = getUserId(ctx);

            tagService.createValue(request, userId)
                    .onSuccess(response -> sendCreated(ctx, response))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void findValuesByGroupId(RoutingContext ctx) {
        try {
            Long groupId = getRequiredQueryLong(ctx, "groupId");

            tagService.findValuesByGroupId(groupId)
                    .onSuccess(list -> sendOk(ctx, list))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    public void deleteValue(RoutingContext ctx) {
        try {
            Long id = getPathId(ctx, "id");
            Long userId = getUserId(ctx);

            tagService.deleteValue(id, userId)
                    .onSuccess(v -> sendNoContent(ctx))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    // ---- SKU Tag Mapping ----

    public void mapSkuTags(RoutingContext ctx) {
        try {
            JsonObject body = requireBody(ctx);
            MapSkuTagsRequest request = JsonUtils.fromJson(body, MapSkuTagsRequest.class);
            Long userId = getUserId(ctx);

            tagService.mapSkuTags(request, userId)
                    .onSuccess(v -> sendOk(ctx, "Tags mapped successfully", null))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }

    // ---- Filter SKUs by tag ----

    public void findSkusByTagValueSlug(RoutingContext ctx) {
        try {
            String tagValueSlug = ctx.queryParams().get("tagValueSlug");
            if (tagValueSlug == null || tagValueSlug.isBlank()) {
                throw AppException.badRequest("Query parameter 'tagValueSlug' is required");
            }

            tagService.findSkusByTagValueSlug(tagValueSlug)
                    .onSuccess(list -> sendOk(ctx, list))
                    .onFailure(err -> handleFailure(ctx, err));
        } catch (Exception e) {
            handleFailure(ctx, e);
        }
    }
}
