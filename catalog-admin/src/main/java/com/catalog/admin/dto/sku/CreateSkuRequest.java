package com.catalog.admin.dto.sku;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSkuRequest {

    private Long productId;
    private String skuCode;
    private BigDecimal sellingPrice;
    private String status;
}
