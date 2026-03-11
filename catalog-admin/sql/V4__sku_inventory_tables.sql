-- V4: SKU and Inventory module tables
-- Run after V3__product_tables.sql

USE catalog_admin;

-- ============================================================
-- skus
-- ============================================================
CREATE TABLE IF NOT EXISTS skus (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id    BIGINT        NOT NULL,
    sku_code      VARCHAR(100)  NOT NULL,
    selling_price DECIMAL(12,2) NOT NULL,
    status        VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_sku_code (sku_code),
    CONSTRAINT fk_sku_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
    INDEX idx_sku_product (product_id),
    INDEX idx_sku_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- sku_inventory
-- ============================================================
CREATE TABLE IF NOT EXISTS sku_inventory (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku_id       BIGINT   NOT NULL,
    quantity     INT      NOT NULL DEFAULT 0,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_inv_sku (sku_id),
    CONSTRAINT fk_inv_sku FOREIGN KEY (sku_id) REFERENCES skus(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
