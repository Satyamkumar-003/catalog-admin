package com.catalog.admin.dto.tag;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MapSkuTagsRequest {

    private Long skuId;
    private List<Long> tagValueIds;
}
