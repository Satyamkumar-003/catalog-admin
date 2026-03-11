package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dao.DepartmentDao;
import com.catalog.admin.dao.SubcategoryDao;
import com.catalog.admin.dto.department.CreateDepartmentRequest;
import com.catalog.admin.dto.department.DepartmentResponse;
import com.catalog.admin.model.Department;
import com.catalog.admin.utils.ValidationUtils;
import io.vertx.core.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

public class DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentService.class);
    private static final String ENTITY_TYPE = "DEPARTMENT";

    private final DepartmentDao departmentDao;
    private final SubcategoryDao subcategoryDao;
    private final AuditService auditService;

    public DepartmentService(DepartmentDao departmentDao, SubcategoryDao subcategoryDao,
                             AuditService auditService) {
        this.departmentDao = departmentDao;
        this.subcategoryDao = subcategoryDao;
        this.auditService = auditService;
    }

    public Future<DepartmentResponse> create(CreateDepartmentRequest request, Long userId) {
        ValidationUtils.requireNonBlank(request.getName(), "name");
        if (request.getSubcategoryId() == null) {
            throw AppException.badRequest("subcategoryId is required");
        }

        return subcategoryDao.findById(request.getSubcategoryId())
                .compose(subOpt -> {
                    if (subOpt.isEmpty()) {
                        return Future.failedFuture(AppException.notFound(
                                "Subcategory not found with id: " + request.getSubcategoryId()));
                    }

                    return departmentDao.existsByNameAndSubcategoryId(request.getName(), request.getSubcategoryId())
                            .compose(exists -> {
                                if (exists) {
                                    return Future.failedFuture(AppException.conflict(
                                            "Department '" + request.getName() +
                                            "' already exists in this subcategory"));
                                }

                                Department department = Department.builder()
                                        .subcategoryId(request.getSubcategoryId())
                                        .name(request.getName().trim())
                                        .priceThresholdPercent(request.getPriceThresholdPercent())
                                        .build();

                                return departmentDao.insert(department)
                                        .compose(id -> departmentDao.findById(id)
                                                .map(opt -> {
                                                    Department created = opt.orElseThrow(() ->
                                                            AppException.internal("Failed to retrieve created department"));
                                                    auditService.logAction(userId, ENTITY_TYPE, id, "CREATE", null, created);
                                                    return toResponse(created);
                                                }));
                            });
                });
    }

    public Future<List<DepartmentResponse>> findBySubcategoryId(Long subcategoryId) {
        return departmentDao.findBySubcategoryId(subcategoryId)
                .map(list -> list.stream()
                        .map(this::toResponse)
                        .collect(Collectors.toList()));
    }

    private DepartmentResponse toResponse(Department d) {
        return DepartmentResponse.builder()
                .id(d.getId())
                .subcategoryId(d.getSubcategoryId())
                .name(d.getName())
                .priceThresholdPercent(d.getPriceThresholdPercent())
                .createdAt(d.getCreatedAt() != null ? d.getCreatedAt().toString() : null)
                .build();
    }
}
