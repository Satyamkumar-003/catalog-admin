-- V3: Product module tables
-- Run after V2__catalog_tables.sql

USE catalog_admin;

-- ============================================================
-- products
-- ============================================================
CREATE TABLE IF NOT EXISTS products (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_id   BIGINT         NOT NULL,
    brand_id        BIGINT         NOT NULL,
    name            VARCHAR(255)   NOT NULL,
    description     VARCHAR(1000),
    base_price      DECIMAL(12,2)  NOT NULL,
    threshold_price DECIMAL(12,2)  NOT NULL,
    status          VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_product_department FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE RESTRICT,
    CONSTRAINT fk_product_brand      FOREIGN KEY (brand_id)      REFERENCES brands(id)      ON DELETE RESTRICT,
    INDEX idx_product_dept (department_id),
    INDEX idx_product_brand (brand_id),
    INDEX idx_product_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- product_versions (stores snapshot before each update)
-- ============================================================
CREATE TABLE IF NOT EXISTS product_versions (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id  BIGINT   NOT NULL,
    old_data    JSON     NOT NULL,
    changed_by  BIGINT   NOT NULL,
    changed_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pv_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    INDEX idx_pv_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
