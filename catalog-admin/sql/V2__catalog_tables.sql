-- V2: Catalog core module tables
-- Run after schema.sql

USE catalog_admin;

-- ============================================================
-- Additional roles for catalog module
-- ============================================================
INSERT INTO roles (name, description) VALUES
    ('CATALOG_MANAGER', 'Can create and update catalog entities'),
    ('VIEWER',          'Read-only access to catalog data')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- ============================================================
-- categories
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(128) NOT NULL,
    description VARCHAR(500),
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- subcategories
-- ============================================================
CREATE TABLE IF NOT EXISTS subcategories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT       NOT NULL,
    name        VARCHAR(128) NOT NULL,
    description VARCHAR(500),
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sc_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    UNIQUE KEY uk_subcategory_name_cat (category_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- departments
-- ============================================================
CREATE TABLE IF NOT EXISTS departments (
    id                       BIGINT AUTO_INCREMENT PRIMARY KEY,
    subcategory_id           BIGINT        NOT NULL,
    name                     VARCHAR(128)  NOT NULL,
    price_threshold_percent  DECIMAL(5,2),
    created_at               DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dept_subcategory FOREIGN KEY (subcategory_id) REFERENCES subcategories(id) ON DELETE CASCADE,
    UNIQUE KEY uk_dept_name_subcat (subcategory_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- brands
-- ============================================================
CREATE TABLE IF NOT EXISTS brands (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(128) NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_brand_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
