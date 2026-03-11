package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dao.SkuDao;
import com.catalog.admin.dao.SkuTagMappingDao;
import com.catalog.admin.dao.TagGroupDao;
import com.catalog.admin.dao.TagValueDao;
import com.catalog.admin.dto.sku.SkuResponse;
import com.catalog.admin.dto.tag.CreateTagGroupRequest;
import com.catalog.admin.dto.tag.CreateTagValueRequest;
import com.catalog.admin.dto.tag.MapSkuTagsRequest;
import com.catalog.admin.dto.tag.TagGroupResponse;
import com.catalog.admin.dto.tag.TagValueResponse;
import com.catalog.admin.model.Sku;
import com.catalog.admin.model.TagGroup;
import com.catalog.admin.model.TagValue;
import com.catalog.admin.utils.ValidationUtils;
import io.vertx.core.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TagService {

    private static final Logger log = LoggerFactory.getLogger(TagService.class);
    private static final String ENTITY_TYPE = "TAG";

    private final TagGroupDao tagGroupDao;
    private final TagValueDao tagValueDao;
    private final SkuTagMappingDao skuTagMappingDao;
    private final SkuDao skuDao;
    private final AuditService auditService;

    public TagService(TagGroupDao tagGroupDao, TagValueDao tagValueDao,
                      SkuTagMappingDao skuTagMappingDao, SkuDao skuDao,
                      AuditService auditService) {
        this.tagGroupDao = tagGroupDao;
        this.tagValueDao = tagValueDao;
        this.skuTagMappingDao = skuTagMappingDao;
        this.skuDao = skuDao;
        this.auditService = auditService;
    }

    // ---- Tag Group operations ----

    public Future<TagGroupResponse> createGroup(CreateTagGroupRequest request, Long userId) {
        ValidationUtils.requireNonBlank(request.getName(), "name");
        ValidationUtils.requireNonBlank(request.getSlug(), "slug");

        return tagGroupDao.existsBySlug(request.getSlug().trim())
                .compose(exists -> {
                    if (exists) {
                        return Future.failedFuture(AppException.conflict(
                                "Tag group with slug '" + request.getSlug() + "' already exists"));
                    }

                    TagGroup group = TagGroup.builder()
                            .name(request.getName().trim())
                            .slug(request.getSlug().trim())
                            .build();

                    return tagGroupDao.insert(group)
                            .compose(id -> tagGroupDao.findById(id)
                                    .map(opt -> {
                                        TagGroup created = opt.orElseThrow(() ->
                                                AppException.internal("Failed to retrieve created tag group"));
                                        auditService.logAction(userId, ENTITY_TYPE, id,
                                                "CREATE_GROUP", null, created);
                                        return toGroupResponse(created);
                                    }));
                });
    }

    public Future<List<TagGroupResponse>> findAllGroups() {
        return tagGroupDao.findAll()
                .map(groups -> groups.stream()
                        .map(this::toGroupResponse)
                        .collect(Collectors.toList()));
    }

    public Future<Void> deleteGroup(Long id, Long userId) {
        return tagGroupDao.findById(id)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(
                                AppException.notFound("Tag group not found with id: " + id));
                    }
                    TagGroup existing = opt.get();
                    return tagGroupDao.deleteById(id)
                            .map(rc -> {
                                auditService.logAction(userId, ENTITY_TYPE, id,
                                        "DELETE_GROUP", existing, null);
                                return null;
                            });
                });
    }

    // ---- Tag Value operations ----

    public Future<TagValueResponse> createValue(CreateTagValueRequest request, Long userId) {
        ValidationUtils.requireNonBlank(request.getName(), "name");
        ValidationUtils.requireNonBlank(request.getSlug(), "slug");

        if (request.getTagGroupId() == null) {
            throw AppException.badRequest("tagGroupId is required");
        }

        return tagGroupDao.findById(request.getTagGroupId())
                .compose(groupOpt -> {
                    if (groupOpt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound(
                                "Tag group not found with id: " + request.getTagGroupId()));
                    }

                    return tagValueDao.existsBySlugAndGroupId(request.getSlug().trim(), request.getTagGroupId())
                            .compose(exists -> {
                                if (exists) {
                                    return Future.failedFuture(AppException.conflict(
                                            "Tag value with slug '" + request.getSlug() +
                                            "' already exists in this group"));
                                }

                                TagValue value = TagValue.builder()
                                        .tagGroupId(request.getTagGroupId())
                                        .name(request.getName().trim())
                                        .slug(request.getSlug().trim())
                                        .build();

                                return tagValueDao.insert(value)
                                        .compose(id -> tagValueDao.findById(id)
                                                .map(opt -> {
                                                    TagValue created = opt.orElseThrow(() ->
                                                            AppException.internal("Failed to retrieve created tag value"));
                                                    auditService.logAction(userId, ENTITY_TYPE, id,
                                                            "CREATE_VALUE", null, created);
                                                    return toValueResponse(created);
                                                }));
                            });
                });
    }

    public Future<List<TagValueResponse>> findValuesByGroupId(Long groupId) {
        return tagValueDao.findByGroupId(groupId)
                .map(values -> values.stream()
                        .map(this::toValueResponse)
                        .collect(Collectors.toList()));
    }

    public Future<Void> deleteValue(Long id, Long userId) {
        return tagValueDao.findById(id)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(
                                AppException.notFound("Tag value not found with id: " + id));
                    }
                    TagValue existing = opt.get();
                    return tagValueDao.deleteById(id)
                            .map(rc -> {
                                auditService.logAction(userId, ENTITY_TYPE, id,
                                        "DELETE_VALUE", existing, null);
                                return null;
                            });
                });
    }

    // ---- SKU Tag Mapping ----

    public Future<Void> mapSkuTags(MapSkuTagsRequest request, Long userId) {
        if (request.getSkuId() == null) {
            throw AppException.badRequest("skuId is required");
        }
        if (request.getTagValueIds() == null || request.getTagValueIds().isEmpty()) {
            throw AppException.badRequest("tagValueIds is required and must not be empty");
        }

        return skuDao.findById(request.getSkuId())
                .compose(skuOpt -> {
                    if (skuOpt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound(
                                "SKU not found with id: " + request.getSkuId()));
                    }

                    return validateTagValueIds(request.getTagValueIds())
                            .compose(v -> {
                                List<Future<?>> insertFutures = request.getTagValueIds().stream()
                                        .<Future<?>>map(tvId -> skuTagMappingDao.insertIgnore(request.getSkuId(), tvId))
                                        .collect(Collectors.toList());

                                return Future.all(new ArrayList<>(insertFutures)).mapEmpty();
                            })
                            .map(v -> {
                                auditService.logAction(userId, ENTITY_TYPE, request.getSkuId(),
                                        "MAP_SKU_TAGS", null, request.getTagValueIds());
                                return null;
                            });
                });
    }

    // ---- Filter SKUs by tag value slug ----

    public Future<List<SkuResponse>> findSkusByTagValueSlug(String tagValueSlug) {
        ValidationUtils.requireNonBlank(tagValueSlug, "tagValueSlug");

        return tagValueDao.findBySlug(tagValueSlug.trim())
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound(
                                "Tag value not found with slug: " + tagValueSlug));
                    }
                    return skuTagMappingDao.findSkusByTagValueId(opt.get().getId());
                })
                .map(skus -> skus.stream()
                        .map(this::toSkuResponse)
                        .collect(Collectors.toList()));
    }

    // ---- Helpers ----

    private Future<Void> validateTagValueIds(List<Long> tagValueIds) {
        List<Future<?>> checks = tagValueIds.stream()
                .<Future<?>>map(tvId -> tagValueDao.findById(tvId)
                        .compose(opt -> {
                            if (opt.isEmpty()) {
                                return Future.failedFuture(AppException.notFound(
                                        "Tag value not found with id: " + tvId));
                            }
                            return Future.succeededFuture();
                        }))
                .collect(Collectors.toList());

        return Future.all(new ArrayList<>(checks)).mapEmpty();
    }

    private TagGroupResponse toGroupResponse(TagGroup g) {
        return TagGroupResponse.builder()
                .id(g.getId())
                .name(g.getName())
                .slug(g.getSlug())
                .createdAt(g.getCreatedAt() != null ? g.getCreatedAt().toString() : null)
                .build();
    }

    private TagValueResponse toValueResponse(TagValue v) {
        return TagValueResponse.builder()
                .id(v.getId())
                .tagGroupId(v.getTagGroupId())
                .name(v.getName())
                .slug(v.getSlug())
                .createdAt(v.getCreatedAt() != null ? v.getCreatedAt().toString() : null)
                .build();
    }

    private SkuResponse toSkuResponse(Sku s) {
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
