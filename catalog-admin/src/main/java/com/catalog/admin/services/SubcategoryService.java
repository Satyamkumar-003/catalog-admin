package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dao.CategoryDao;
import com.catalog.admin.dao.SubcategoryDao;
import com.catalog.admin.dto.subcategory.CreateSubcategoryRequest;
import com.catalog.admin.dto.subcategory.SubcategoryResponse;
import com.catalog.admin.model.Subcategory;
import com.catalog.admin.utils.ValidationUtils;
import io.vertx.core.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

public class SubcategoryService {

    private static final Logger log = LoggerFactory.getLogger(SubcategoryService.class);
    private static final String ENTITY_TYPE = "SUBCATEGORY";

    private final SubcategoryDao subcategoryDao;
    private final CategoryDao categoryDao;
    private final AuditService auditService;

    public SubcategoryService(SubcategoryDao subcategoryDao, CategoryDao categoryDao,
                              AuditService auditService) {
        this.subcategoryDao = subcategoryDao;
        this.categoryDao = categoryDao;
        this.auditService = auditService;
    }

    public Future<SubcategoryResponse> create(CreateSubcategoryRequest request, Long userId) {
        ValidationUtils.requireNonBlank(request.getName(), "name");
        if (request.getCategoryId() == null) {
            throw AppException.badRequest("categoryId is required");
        }

        return categoryDao.findById(request.getCategoryId())
                .compose(catOpt -> {
                    if (catOpt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound(
                                "Category not found with id: " + request.getCategoryId()));
                    }

                    return subcategoryDao.existsByNameAndCategoryId(request.getName(), request.getCategoryId())
                            .compose(exists -> {
                                if (exists) {
                                    return Future.failedFuture(AppException.conflict(
                                            "Subcategory '" + request.getName() +
                                            "' already exists in this category"));
                                }

                                Subcategory subcategory = Subcategory.builder()
                                        .categoryId(request.getCategoryId())
                                        .name(request.getName().trim())
                                        .description(request.getDescription())
                                        .build();

                                return subcategoryDao.insert(subcategory)
                                        .compose(id -> subcategoryDao.findById(id)
                                                .map(opt -> {
                                                    Subcategory created = opt.orElseThrow(() ->
                                                            AppException.internal("Failed to retrieve created subcategory"));
                                                    auditService.logAction(userId, ENTITY_TYPE, id, "CREATE", null, created);
                                                    return toResponse(created);
                                                }));
                            });
                });
    }

    public Future<List<SubcategoryResponse>> findByCategoryId(Long categoryId) {
        return subcategoryDao.findByCategoryId(categoryId)
                .map(list -> list.stream()
                        .map(this::toResponse)
                        .collect(Collectors.toList()));
    }

    private SubcategoryResponse toResponse(Subcategory s) {
        return SubcategoryResponse.builder()
                .id(s.getId())
                .categoryId(s.getCategoryId())
                .name(s.getName())
                .description(s.getDescription())
                .createdAt(s.getCreatedAt() != null ? s.getCreatedAt().toString() : null)
                .build();
    }
}
