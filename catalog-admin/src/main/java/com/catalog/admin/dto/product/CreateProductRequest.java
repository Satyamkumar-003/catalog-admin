package com.catalog.admin.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequest {

    private Long departmentId;
    private Long brandId;
    private String name;
    private String description;
    private BigDecimal basePrice;
    private BigDecimal thresholdPrice;
    private String status;
}
