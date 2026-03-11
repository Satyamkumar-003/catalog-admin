-- V5: Tag module tables
-- Run after V4__sku_inventory_tables.sql

USE catalog_admin;

-- ============================================================
-- tag_groups
-- ============================================================
CREATE TABLE IF NOT EXISTS tag_groups (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(128) NOT NULL,
    slug       VARCHAR(128) NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tag_group_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- tag_values
-- ============================================================
CREATE TABLE IF NOT EXISTS tag_values (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    tag_group_id  BIGINT       NOT NULL,
    name          VARCHAR(128) NOT NULL,
    slug          VARCHAR(128) NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tv_group FOREIGN KEY (tag_group_id) REFERENCES tag_groups(id) ON DELETE CASCADE,
    UNIQUE KEY uk_tag_value_slug_group (tag_group_id, slug),
    INDEX idx_tv_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- sku_tag_mapping
-- ============================================================
CREATE TABLE IF NOT EXISTS sku_tag_mapping (
    sku_id       BIGINT NOT NULL,
    tag_value_id BIGINT NOT NULL,
    PRIMARY KEY (sku_id, tag_value_id),
    CONSTRAINT fk_stm_sku FOREIGN KEY (sku_id)       REFERENCES skus(id)       ON DELETE CASCADE,
    CONSTRAINT fk_stm_tv  FOREIGN KEY (tag_value_id)  REFERENCES tag_values(id) ON DELETE CASCADE,
    INDEX idx_stm_tag_value (tag_value_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
