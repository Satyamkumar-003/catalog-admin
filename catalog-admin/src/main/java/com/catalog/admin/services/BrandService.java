package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dao.BrandDao;
import com.catalog.admin.dto.brand.BrandResponse;
import com.catalog.admin.dto.brand.CreateBrandRequest;
import com.catalog.admin.model.Brand;
import com.catalog.admin.utils.ValidationUtils;
import io.vertx.core.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

public class BrandService {

    private static final Logger log = LoggerFactory.getLogger(BrandService.class);
    private static final String ENTITY_TYPE = "BRAND";

    private final BrandDao brandDao;
    private final AuditService auditService;

    public BrandService(BrandDao brandDao, AuditService auditService) {
        this.brandDao = brandDao;
        this.auditService = auditService;
    }

    public Future<BrandResponse> create(CreateBrandRequest request, Long userId) {
        ValidationUtils.requireNonBlank(request.getName(), "name");

        return brandDao.existsByName(request.getName())
                .compose(exists -> {
                    if (exists) {
                        return Future.failedFuture(AppException.conflict(
                                "Brand with name '" + request.getName() + "' already exists"));
                    }

                    Brand brand = Brand.builder()
                            .name(request.getName().trim())
                            .build();

                    return brandDao.insert(brand)
                            .compose(id -> brandDao.findById(id)
                                    .map(opt -> {
                                        Brand created = opt.orElseThrow(() ->
                                                AppException.internal("Failed to retrieve created brand"));
                                        auditService.logAction(userId, ENTITY_TYPE, id, "CREATE", null, created);
                                        return toResponse(created);
                                    }));
                });
    }

    public Future<List<BrandResponse>> findAll() {
        return brandDao.findAll()
                .map(brands -> brands.stream()
                        .map(this::toResponse)
                        .collect(Collectors.toList()));
    }

    private BrandResponse toResponse(Brand b) {
        return BrandResponse.builder()
                .id(b.getId())
                .name(b.getName())
                .createdAt(b.getCreatedAt() != null ? b.getCreatedAt().toString() : null)
                .build();
    }
}
