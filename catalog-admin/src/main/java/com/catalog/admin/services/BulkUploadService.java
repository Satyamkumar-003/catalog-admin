package com.catalog.admin.services;

import com.catalog.admin.common.AppException;
import com.catalog.admin.dto.bulk.BulkCsvRow;
import com.catalog.admin.dto.bulk.BulkUploadResponse;
import io.vertx.core.Future;
import io.vertx.core.buffer.Buffer;
import io.vertx.mysqlclient.MySQLClient;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.SqlConnection;
import io.vertx.sqlclient.Transaction;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BulkUploadService {

    private static final Logger log = LoggerFactory.getLogger(BulkUploadService.class);

    private static final String INSERT_PRODUCT_SQL =
            "INSERT INTO products (department_id, brand_id, name, description, " +
            "base_price, threshold_price, status) VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')";

    private static final String INSERT_SKU_SQL =
            "INSERT INTO skus (product_id, sku_code, selling_price, status) VALUES (?, ?, ?, 'ACTIVE')";

    private static final String INSERT_INVENTORY_SQL =
            "INSERT INTO sku_inventory (sku_id, quantity) VALUES (?, ?)";

    private static final String CHECK_DEPARTMENT_SQL =
            "SELECT COUNT(*) AS cnt FROM departments WHERE id = ?";

    private static final String CHECK_BRAND_SQL =
            "SELECT COUNT(*) AS cnt FROM brands WHERE id = ?";

    private static final String CHECK_SKU_CODE_SQL =
            "SELECT COUNT(*) AS cnt FROM skus WHERE sku_code = ?";

    private static final String EXPECTED_HEADER =
            "product_name,department_id,brand_id,description,base_price,threshold_price,sku_code,selling_price,quantity";

    private final MySQLPool pool;
    private final AuditService auditService;

    public BulkUploadService(MySQLPool pool, AuditService auditService) {
        this.pool = pool;
        this.auditService = auditService;
    }

    public Future<BulkUploadResponse> processCsv(Buffer fileBuffer, Long userId) {
        List<BulkCsvRow> rows;
        try {
            rows = parseCsv(fileBuffer);
        } catch (AppException e) {
            return Future.failedFuture(e);
        }

        if (rows.isEmpty()) {
            return Future.failedFuture(AppException.badRequest("CSV file contains no data rows"));
        }

        return pool.getConnection()
                .compose(conn -> validateAllRows(conn, rows)
                        .compose(v -> executeTransaction(conn, rows))
                        .onComplete(ar -> conn.close())
                )
                .map(count -> {
                    auditService.logAction(userId, "BULK_UPLOAD", null,
                            "CREATE", null, "Inserted " + count + " products");
                    return BulkUploadResponse.builder()
                            .message("Bulk upload successful")
                            .rowsProcessed(count)
                            .build();
                });
    }

    private List<BulkCsvRow> parseCsv(Buffer fileBuffer) {
        String content = fileBuffer.toString("UTF-8");
        String[] lines = content.split("\\r?\\n");

        if (lines.length < 2) {
            throw AppException.badRequest("CSV file must contain a header row and at least one data row");
        }

        String header = lines[0].trim().toLowerCase().replaceAll("\\s+", "");
        String expectedNormalized = EXPECTED_HEADER.toLowerCase().replaceAll("\\s+", "");
        if (!header.equals(expectedNormalized)) {
            throw AppException.badRequest(
                    "Invalid CSV header. Expected: " + EXPECTED_HEADER);
        }

        List<BulkCsvRow> rows = new ArrayList<>();
        Set<String> skuCodesInFile = new HashSet<>();

        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }

            int rowNum = i + 1;
            String[] cols = line.split(",", -1);

            if (cols.length != 9) {
                throw AppException.badRequest(
                        "Row " + rowNum + ": Expected 9 columns, found " + cols.length);
            }

            try {
                String productName = cols[0].trim();
                Long departmentId = parseLong(cols[1].trim(), rowNum, "department_id");
                Long brandId = parseLong(cols[2].trim(), rowNum, "brand_id");
                String description = cols[3].trim();
                BigDecimal basePrice = parseDecimal(cols[4].trim(), rowNum, "base_price");
                BigDecimal thresholdPrice = parseDecimal(cols[5].trim(), rowNum, "threshold_price");
                String skuCode = cols[6].trim();
                BigDecimal sellingPrice = parseDecimal(cols[7].trim(), rowNum, "selling_price");
                int quantity = parseInt(cols[8].trim(), rowNum, "quantity");

                if (productName.isEmpty()) {
                    throw AppException.badRequest("Row " + rowNum + ": product_name is required");
                }
                if (skuCode.isEmpty()) {
                    throw AppException.badRequest("Row " + rowNum + ": sku_code is required");
                }

                if (basePrice.compareTo(thresholdPrice) < 0) {
                    throw AppException.badRequest(
                            "Row " + rowNum + ": Base price cannot be lower than threshold price");
                }

                if (sellingPrice.compareTo(thresholdPrice) < 0) {
                    throw AppException.badRequest(
                            "Row " + rowNum + ": Selling price cannot be lower than product threshold price");
                }

                if (quantity < 0) {
                    throw AppException.badRequest(
                            "Row " + rowNum + ": Quantity cannot be negative");
                }

                if (!skuCodesInFile.add(skuCode)) {
                    throw AppException.badRequest(
                            "Row " + rowNum + ": Duplicate sku_code '" + skuCode + "' within the file");
                }

                rows.add(BulkCsvRow.builder()
                        .rowNumber(rowNum)
                        .productName(productName)
                        .departmentId(departmentId)
                        .brandId(brandId)
                        .description(description)
                        .basePrice(basePrice)
                        .thresholdPrice(thresholdPrice)
                        .skuCode(skuCode)
                        .sellingPrice(sellingPrice)
                        .quantity(quantity)
                        .build());
            } catch (AppException e) {
                throw e;
            } catch (Exception e) {
                throw AppException.badRequest("Row " + rowNum + ": " + e.getMessage());
            }
        }

        return rows;
    }

    /**
     * Validates all rows against the database before starting the transaction:
     * department existence, brand existence, and sku_code uniqueness.
     */
    private Future<Void> validateAllRows(SqlConnection conn, List<BulkCsvRow> rows) {
        Future<Void> chain = Future.succeededFuture();

        for (BulkCsvRow row : rows) {
            chain = chain.compose(v -> validateRowAgainstDb(conn, row));
        }

        return chain;
    }

    private Future<Void> validateRowAgainstDb(SqlConnection conn, BulkCsvRow row) {
        return conn.preparedQuery(CHECK_DEPARTMENT_SQL)
                .execute(Tuple.of(row.getDepartmentId()))
                .compose(rs -> {
                    long cnt = rs.iterator().next().getLong("cnt");
                    if (cnt == 0) {
                        return Future.failedFuture(AppException.badRequest(
                                "Row " + row.getRowNumber() + ": Department not found with id " + row.getDepartmentId()));
                    }
                    return conn.preparedQuery(CHECK_BRAND_SQL)
                            .execute(Tuple.of(row.getBrandId()));
                })
                .compose(rs -> {
                    long cnt = rs.iterator().next().getLong("cnt");
                    if (cnt == 0) {
                        return Future.failedFuture(AppException.badRequest(
                                "Row " + row.getRowNumber() + ": Brand not found with id " + row.getBrandId()));
                    }
                    return conn.preparedQuery(CHECK_SKU_CODE_SQL)
                            .execute(Tuple.of(row.getSkuCode()));
                })
                .compose(rs -> {
                    long cnt = rs.iterator().next().getLong("cnt");
                    if (cnt > 0) {
                        return Future.failedFuture(AppException.badRequest(
                                "Row " + row.getRowNumber() + ": sku_code '" + row.getSkuCode() + "' already exists"));
                    }
                    return Future.succeededFuture();
                });
    }

    /**
     * Executes the full insert within a single transaction.
     * On any failure the transaction is rolled back.
     */
    private Future<Integer> executeTransaction(SqlConnection conn, List<BulkCsvRow> rows) {
        return conn.begin()
                .compose(tx -> insertAllRows(conn, tx, rows, 0)
                        .compose(count -> tx.commit().map(count))
                        .recover(err -> tx.rollback()
                                .compose(v -> Future.<Integer>failedFuture(err))
                                .recover(rbErr -> {
                                    log.error("Rollback also failed", rbErr);
                                    return Future.<Integer>failedFuture(err);
                                })
                        )
                );
    }

    /**
     * Sequentially inserts product → SKU → inventory for each row inside the transaction.
     * Sequential processing keeps the reactive chain simple and avoids contention.
     */
    private Future<Integer> insertAllRows(SqlConnection conn, Transaction tx,
                                          List<BulkCsvRow> rows, int index) {
        if (index >= rows.size()) {
            return Future.succeededFuture(rows.size());
        }

        BulkCsvRow row = rows.get(index);

        return conn.preparedQuery(INSERT_PRODUCT_SQL)
                .execute(Tuple.of(
                        row.getDepartmentId(),
                        row.getBrandId(),
                        row.getProductName(),
                        row.getDescription(),
                        row.getBasePrice(),
                        row.getThresholdPrice()))
                .compose(productResult -> {
                    Long productId = productResult.property(MySQLClient.LAST_INSERTED_ID);

                    return conn.preparedQuery(INSERT_SKU_SQL)
                            .execute(Tuple.of(
                                    productId,
                                    row.getSkuCode(),
                                    row.getSellingPrice()));
                })
                .compose(skuResult -> {
                    Long skuId = skuResult.property(MySQLClient.LAST_INSERTED_ID);

                    return conn.preparedQuery(INSERT_INVENTORY_SQL)
                            .execute(Tuple.of(skuId, row.getQuantity()));
                })
                .compose(invResult -> insertAllRows(conn, tx, rows, index + 1));
    }

    private Long parseLong(String value, int rowNum, String field) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw AppException.badRequest(
                    "Row " + rowNum + ": Invalid numeric value for " + field + ": '" + value + "'");
        }
    }

    private BigDecimal parseDecimal(String value, int rowNum, String field) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw AppException.badRequest(
                    "Row " + rowNum + ": Invalid decimal value for " + field + ": '" + value + "'");
        }
    }

    private int parseInt(String value, int rowNum, String field) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw AppException.badRequest(
                    "Row " + rowNum + ": Invalid integer value for " + field + ": '" + value + "'");
        }
    }
}
