package com.catalog.admin.dto.audit;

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
public class AuditLogResponse {

    private Long id;
    private Long userId;
    private String entityType;
    private Long entityId;
    private String action;
    private Object oldValue;
    private Object newValue;
    private String createdAt;
}
