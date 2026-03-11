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
public class Subcategory {

    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
}
