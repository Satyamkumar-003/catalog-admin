package com.catalog.admin.dto.bulk;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkCsvRow {

    private int rowNumber;
    private String productName;
    private Long departmentId;
    private Long brandId;
    private String description;
    private BigDecimal basePrice;
    private BigDecimal thresholdPrice;
    private String skuCode;
    private BigDecimal sellingPrice;
    private int quantity;
}
