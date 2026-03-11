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
public class AuditLog {

    private Long id;
    private Long userId;
    private String entityType;
    private Long entityId;
    private String action;
    private String oldValue;
    private String newValue;
    private LocalDateTime createdAt;
}
