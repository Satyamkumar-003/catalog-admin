package com.catalog.admin.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    private Long id;
    private Long departmentId;
    private Long brandId;
    private String name;
    private String description;
    private BigDecimal basePrice;
    private BigDecimal thresholdPrice;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
