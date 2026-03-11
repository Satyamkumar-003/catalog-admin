package com.catalog.admin.dto.sku;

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
public class SkuResponse {

    private Long id;
    private Long productId;
    private String skuCode;
    private BigDecimal sellingPrice;
    private String status;
    private String createdAt;
    private String updatedAt;
}
