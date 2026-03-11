package com.catalog.admin.dto.department;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateDepartmentRequest {

    private Long subcategoryId;
    private String name;
    private BigDecimal priceThresholdPercent;
}
