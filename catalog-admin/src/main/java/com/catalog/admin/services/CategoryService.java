package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dao.CategoryDao;
import com.catalog.admin.dto.category.CategoryResponse;
import com.catalog.admin.dto.category.CreateCategoryRequest;
import com.catalog.admin.dto.category.UpdateCategoryRequest;
import com.catalog.admin.model.Category;
import com.catalog.admin.utils.ValidationUtils;
import io.vertx.core.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);
    private static final String ENTITY_TYPE = "CATEGORY";

    private final CategoryDao categoryDao;
    private final AuditService auditService;

    public CategoryService(CategoryDao categoryDao, AuditService auditService) {
        this.categoryDao = categoryDao;
        this.auditService = auditService;
    }

    public Future<CategoryResponse> create(CreateCategoryRequest request, Long userId) {
        ValidationUtils.requireNonBlank(request.getName(), "name");

        String status = request.getStatus() != null ? request.getStatus() : "ACTIVE";

        return categoryDao.existsByName(request.getName())
                .compose(exists -> {
                    if (exists) {
                        return Future.failedFuture(AppException.conflict(
                                "Category with name '" + request.getName() + "' already exists"));
                    }

                    Category category = Category.builder()
                            .name(request.getName().trim())
                            .description(request.getDescription())
                            .status(status)
                            .build();

                    return categoryDao.insert(category)
                            .compose(id -> categoryDao.findById(id)
                                    .map(opt -> {
                                        Category created = opt.orElseThrow(() ->
                                                AppException.internal("Failed to retrieve created category"));
                                        auditService.logAction(userId, ENTITY_TYPE, id, "CREATE", null, created);
                                        return toResponse(created);
                                    }));
                });
    }

    public Future<List<CategoryResponse>> findAll() {
        return categoryDao.findAll()
                .map(categories -> categories.stream()
                        .map(this::toResponse)
                        .collect(Collectors.toList()));
    }

    public Future<CategoryResponse> findById(Long id) {
        return categoryDao.findById(id)
                .map(opt -> opt.map(this::toResponse)
                        .orElseThrow(() -> AppException.notFound("Category not found with id: " + id)));
    }

    public Future<CategoryResponse> update(Long id, UpdateCategoryRequest request, Long userId) {
        return categoryDao.findById(id)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound("Category not found with id: " + id));
                    }

                    Category existing = opt.get();

                    String newName = request.getName() != null ? request.getName().trim() : existing.getName();
                    String newDescription = request.getDescription() != null ? request.getDescription() : existing.getDescription();
                    String newStatus = request.getStatus() != null ? request.getStatus() : existing.getStatus();

                    Future<Boolean> nameCheck = !newName.equals(existing.getName())
                            ? categoryDao.existsByNameExcludingId(newName, id)
                            : Future.succeededFuture(false);

                    return nameCheck.compose(nameExists -> {
                        if (nameExists) {
                            return Future.failedFuture(AppException.conflict(
                                    "Category with name '" + newName + "' already exists"));
                        }

                        Category updated = Category.builder()
                                .name(newName)
                                .description(newDescription)
                                .status(newStatus)
                                .build();

                        return categoryDao.update(id, updated)
                                .compose(rowCount -> categoryDao.findById(id)
                                        .map(updatedOpt -> {
                                            Category result = updatedOpt.orElseThrow(() ->
                                                    AppException.internal("Failed to retrieve updated category"));
                                            auditService.logAction(userId, ENTITY_TYPE, id, "UPDATE", existing, result);
                                            return toResponse(result);
                                        }));
                    });
                });
    }

    public Future<Void> delete(Long id, Long userId) {
        return categoryDao.findById(id)
                .compose(opt -> {
                    if (opt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound("Category not found with id: " + id));
                    }
                    Category existing = opt.get();
                    return categoryDao.deleteById(id)
                            .map(rowCount -> {
                                auditService.logAction(userId, ENTITY_TYPE, id, "DELETE", existing, null);
                                return null;
                            });
                });
    }

    private CategoryResponse toResponse(Category c) {
        return CategoryResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .description(c.getDescription())
                .status(c.getStatus())
                .createdAt(c.getCreatedAt() != null ? c.getCreatedAt().toString() : null)
                .updatedAt(c.getUpdatedAt() != null ? c.getUpdatedAt().toString() : null)
                .build();
    }
}
