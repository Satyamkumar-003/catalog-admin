package com.catalog.admin.dto.tag;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTagValueRequest {

    private Long tagGroupId;
    private String name;
    private String slug;
}
