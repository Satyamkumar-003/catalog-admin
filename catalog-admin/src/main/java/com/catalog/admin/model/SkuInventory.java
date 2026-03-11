package com.catalog.admin.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkuInventory {

    private Long id;
    private Long skuId;
    private int quantity;
    private LocalDateTime lastUpdated;
}
