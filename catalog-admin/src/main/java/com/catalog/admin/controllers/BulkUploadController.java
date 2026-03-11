package com.catalog.admin.controllers;

import com.catalog.admin.common.AppException;
import com.catalog.admin.services.BulkUploadService;
import io.vertx.core.Vertx;
import io.vertx.ext.web.FileUpload;
import io.vertx.ext.web.RoutingContext;

import java.util.List;

public class BulkUploadController extends BaseController {

    private final BulkUploadService bulkUploadService;
    private final Vertx vertx;

    public BulkUploadController(BulkUploadService bulkUploadService, Vertx vertx) {
        this.bulkUploadService = bulkUploadService;
        this.vertx = vertx;
    }

    public void uploadProducts(RoutingContext ctx) {
        try {
            List<FileUpload> uploads = ctx.fileUploads();

            if (uploads.isEmpty()) {
                throw AppException.badRequest("No file uploaded. Please upload a CSV file.");
            }

            FileUpload file = uploads.stream()
                    .filter(f -> "file".equals(f.name()))
                    .findFirst()
                    .orElseThrow(() -> AppException.badRequest(
                            "File field 'file' is required"));

            String fileName = file.fileName();
            if (fileName == null || !fileName.toLowerCase().endsWith(".csv")) {
                throw AppException.badRequest("Only CSV files are accepted");
            }

            Long userId = getUserId(ctx);

            vertx.fileSystem().readFile(file.uploadedFileName())
                    .compose(buffer -> bulkUploadService.processCsv(buffer, userId))
                    .onSuccess(response -> sendOk(ctx, response.getMessage(), response))
                    .onFailure(err -> handleFailure(ctx, err))
                    .onComplete(ar -> cleanupUploads(ctx));

        } catch (Exception e) {
            cleanupUploads(ctx);
            handleFailure(ctx, e);
        }
    }

    private void cleanupUploads(RoutingContext ctx) {
        for (FileUpload upload : ctx.fileUploads()) {
            vertx.fileSystem().delete(upload.uploadedFileName())
                    .onFailure(err -> { /* best-effort cleanup */ });
        }
    }
}
