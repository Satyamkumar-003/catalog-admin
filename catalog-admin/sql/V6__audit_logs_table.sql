-- V6: Audit logs table
-- Run after V5__tag_tables.sql

USE catalog_admin;

CREATE TABLE IF NOT EXISTS audit_logs (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NULL,
    entity_type VARCHAR(64)  NOT NULL,
    entity_id   BIGINT       NULL,
    action      VARCHAR(64)  NOT NULL,
    old_value   JSON         NULL,
    new_value   JSON         NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_entity (entity_type, entity_id),
    INDEX idx_audit_user   (user_id),
    INDEX idx_audit_action (action),
    INDEX idx_audit_time   (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
