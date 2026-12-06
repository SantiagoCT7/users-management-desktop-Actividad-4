-- =====================================================================
-- DDL (Data Definition Language) - Actividad 4
-- Proyecto : users-management-desktop (Arquitectura Hexagonal + DDD)
-- CEA      : Laboratorio de control de calidad
-- Motor    : MySQL 8.x (compatible con Aiven for MySQL y TiDB Cloud)
--
-- Uso      : ejecutar dentro de la base de datos ya creada en el servicio remoto
--            (en Aiven es "defaultdb"; no se hace CREATE DATABASE ni USE aqui):
--            mysql --ssl-mode=REQUIRED -h HOST -P PUERTO -u USUARIO -p BASE < 01_ddl_laboratorio.sql
--
-- ATENCION : los DROP TABLE borran las tablas del CEA si ya existian.
-- Las tablas users y samples conservan EXACTAMENTE la estructura de la Actividad 3
-- (backup_crud_laboratorio.sql), por lo que el CRUD existente sigue funcionando.
-- =====================================================================

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS certificates;
DROP TABLE IF EXISTS measurements;
DROP TABLE IF EXISTS tests;
DROP TABLE IF EXISTS test_types;
DROP TABLE IF EXISTS batches;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS samples;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- users (Actividad 1-3, sin cambios). Aqui: jefe, analistas y director.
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

-- ---------------------------------------------------------------------
-- samples (Actividad 3, sin cambios). id = codigo unico asignado por el jefe de laboratorio.
-- batch_code referencia logicamente a batches.batch_code (sin FK fisica para no cambiar el
-- comportamiento del CRUD de muestras; ver docs/modelo-relacional.md).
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

-- ---------------------------------------------------------------------
-- customers: empresas que envian productos al laboratorio
-- ---------------------------------------------------------------------
CREATE TABLE customers (
    id              VARCHAR(20)  NOT NULL PRIMARY KEY,
    name            VARCHAR(150) NOT NULL,
    contact_email   VARCHAR(150) NOT NULL,
    phone           VARCHAR(30),
    city            VARCHAR(80)  NOT NULL,
    region          VARCHAR(80)  NOT NULL,
    registered_at   DATE         NOT NULL,
    INDEX idx_customers_region (region)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- batches: lote de producto que pertenece a un cliente
-- ---------------------------------------------------------------------
CREATE TABLE batches (
    batch_code      VARCHAR(50)  NOT NULL PRIMARY KEY,
    customer_id     VARCHAR(20)  NOT NULL,
    produced_date   DATE         NOT NULL,
    units           INT          NOT NULL,
    CONSTRAINT fk_batches_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- test_types: tipo de ensayo segun la normativa; define las condiciones minimas
-- ---------------------------------------------------------------------
CREATE TABLE test_types (
    id            INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code          VARCHAR(20)   NOT NULL UNIQUE,
    name          VARCHAR(120)  NOT NULL,
    unit          VARCHAR(20)   NOT NULL,
    min_required  DECIMAL(12,3) NULL,
    max_allowed   DECIMAL(12,3) NULL,
    price         DECIMAL(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- tests (ensayos): una muestra puede reutilizarse en varios ensayos
-- ---------------------------------------------------------------------
CREATE TABLE tests (
    id            INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    sample_id     VARCHAR(36)   NOT NULL,
    test_type_id  INT           NOT NULL,
    analyst_id    VARCHAR(36)   NOT NULL,
    performed_at  DATE          NOT NULL,
    result        ENUM('PENDING', 'PASSED', 'FAILED') NOT NULL DEFAULT 'PENDING',
    fee           DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_tests_sample   FOREIGN KEY (sample_id)    REFERENCES samples (id),
    CONSTRAINT fk_tests_type     FOREIGN KEY (test_type_id) REFERENCES test_types (id),
    CONSTRAINT fk_tests_analyst  FOREIGN KEY (analyst_id)   REFERENCES users (id),
    INDEX idx_tests_performed_at (performed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- measurements: medidas tomadas en cada ensayo (aparecen en el informe final)
-- ---------------------------------------------------------------------
CREATE TABLE measurements (
    id               INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    test_id          INT           NOT NULL,
    parameter        VARCHAR(80)   NOT NULL,
    measured_value   DECIMAL(14,4) NOT NULL,
    unit             VARCHAR(20)   NOT NULL,
    CONSTRAINT fk_measurements_test FOREIGN KEY (test_id) REFERENCES tests (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- certificates: certificado de calidad por lote, firmado por el director
-- ---------------------------------------------------------------------
CREATE TABLE certificates (
    id          INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    batch_code  VARCHAR(50) NOT NULL,
    issued_at   DATE        NOT NULL,
    signed_by   VARCHAR(36) NULL,
    status      ENUM('DRAFT', 'SIGNED') NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_certificates_batch  FOREIGN KEY (batch_code) REFERENCES batches (batch_code),
    CONSTRAINT fk_certificates_signer FOREIGN KEY (signed_by)  REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
