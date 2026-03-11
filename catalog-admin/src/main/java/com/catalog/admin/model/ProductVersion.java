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
public class ProductVersion {

    private Long id;
    private Long productId;
    private String oldData;
    private Long changedBy;
    private LocalDateTime changedAt;
}
