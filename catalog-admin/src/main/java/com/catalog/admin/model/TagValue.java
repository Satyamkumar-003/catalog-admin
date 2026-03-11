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
public class TagValue {

    private Long id;
    private Long tagGroupId;
    private String name;
    private String slug;
    private LocalDateTime createdAt;
}
