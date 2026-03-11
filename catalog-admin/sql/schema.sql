-- catalog-admin database schema
-- Run this against your MySQL 8.x instance

CREATE DATABASE IF NOT EXISTS catalog_admin
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE catalog_admin;

-- ============================================================
-- users table
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(64)  NOT NULL,
    email       VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- roles table
-- ============================================================
CREATE TABLE IF NOT EXISTS roles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    description VARCHAR(255),
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- user_roles junction table
-- ============================================================
CREATE TABLE IF NOT EXISTS user_roles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    role_id     BIGINT NOT NULL,
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- Seed data
-- ============================================================

-- Default roles
INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'Full system administrator'),
    ('USER',  'Standard authenticated user')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- Default admin user  (password: admin123 — change immediately in production)
-- BCrypt hash for 'admin123' with cost 12
INSERT INTO users (username, email, password_hash, active) VALUES
    ('admin', 'admin@catalog.local', '$2a$12$LJ3m4ys3LyPBOjpOkHN5/.QhGAR3GM1Gp8FAsZkP8tU5s1CPUhJQK', TRUE)
ON DUPLICATE KEY UPDATE username = VALUES(username);

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ADMIN'
ON DUPLICATE KEY UPDATE assigned_at = CURRENT_TIMESTAMP;
