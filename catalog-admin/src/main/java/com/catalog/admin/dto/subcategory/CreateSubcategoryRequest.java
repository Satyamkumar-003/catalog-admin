package com.catalog.admin.dto.subcategory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSubcategoryRequest {

    private Long categoryId;
    private String name;
    private String description;
}
