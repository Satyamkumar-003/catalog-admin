package com.catalog.admin.dto.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductResponse {

    private Long id;
    private Long departmentId;
    private Long brandId;
    private String name;
    private String description;
    private BigDecimal basePrice;
    private BigDecimal thresholdPrice;
    private String status;
    private String createdAt;
    private String updatedAt;
}
