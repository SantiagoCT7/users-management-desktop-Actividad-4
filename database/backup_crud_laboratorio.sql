-- =====================================================================
-- Backup (script) de la base de datos local MySQL 8.x
-- Proyecto : users-management-desktop (Arquitectura Hexagonal + DDD)
-- CEA      : Laboratorio de control de calidad - gestión de MUESTRAS
-- Uso      : mysql -u root -p < backup_crud_laboratorio.sql
-- =====================================================================

DROP DATABASE IF EXISTS crud_usuarios;
CREATE DATABASE crud_usuarios
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE crud_usuarios;

-- ---------------------------------------------------------------------
-- Tabla users (casos de uso originales; no se modifica)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('ADMIN', 'MEMBER', 'REVIEWER') NOT NULL,
    status      ENUM('ACTIVE', 'INACTIVE', 'PENDING', 'BLOCKED') NOT NULL DEFAULT 'PENDING',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Usuario inicial (mismo registro del schema.sql original; el hash es un placeholder:
-- crea tus usuarios desde la CLI, opción 3, para tener un hash BCrypt real).
INSERT INTO users (id, name, email, password, role, status) VALUES
('00000000-0000-0000-0000-000000000001', 'Administrador', 'admin@example.com',
 '$2a$12$placeholderHashReplaceWithRealBCryptHash', 'ADMIN', 'ACTIVE');

-- ---------------------------------------------------------------------
-- Tabla samples (nueva entidad del CEA: muestra de un lote de producto)
-- id = código único asignado por el jefe de laboratorio
-- ---------------------------------------------------------------------
CREATE TABLE samples (
    id             VARCHAR(36)  NOT NULL PRIMARY KEY,
    product_name   VARCHAR(150) NOT NULL,
    batch_code     VARCHAR(50)  NOT NULL,
    received_date  DATE         NOT NULL,
    status         ENUM('RECEIVED', 'IN_ANALYSIS', 'ANALYZED', 'DISCARDED') NOT NULL DEFAULT 'RECEIVED',
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_samples_batch_code (batch_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO samples (id, product_name, batch_code, received_date, status) VALUES
('MUE-001', 'Leche entera UHT',     'LOTE-2026-001', '2026-11-02', 'ANALYZED'),
('MUE-002', 'Yogurt natural',       'LOTE-2026-014', '2026-11-05', 'IN_ANALYSIS'),
('MUE-003', 'Queso campesino',      'LOTE-2026-020', '2026-11-10', 'RECEIVED');
