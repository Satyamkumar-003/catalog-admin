package com.catalog.admin.dto.subcategory;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubcategoryResponse {

    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private String createdAt;
}
