-- =====================================================================
-- DML (Data Manipulation Language) - datos de PRUEBA de la Actividad 4
-- Ejecutar despues de 01_ddl_laboratorio.sql, en la misma base de datos.
-- Todos los datos son ficticios. Los hash de contrasena son marcadores de posicion:
-- no corresponden a ninguna contrasena real (crea usuarios reales desde la CLI, opcion 3).
-- =====================================================================

-- users: administrador inicial + jefe, analistas y director del laboratorio
INSERT INTO users (id, name, email, password, role, status) VALUES
('00000000-0000-0000-0000-000000000001', 'Administrador',  'admin@example.com',         '$2a$12$placeholderHashReplaceWithRealBCryptHash', 'ADMIN',    'ACTIVE'),
('00000000-0000-0000-0000-000000000002', 'Laura Gomez',    'laura.gomez@lab.example',   '$2a$12$placeholderHashReplaceWithRealBCryptHash', 'ADMIN',    'ACTIVE'),
('00000000-0000-0000-0000-000000000003', 'Carlos Pardo',   'carlos.pardo@lab.example',  '$2a$12$placeholderHashReplaceWithRealBCryptHash', 'MEMBER',   'ACTIVE'),
('00000000-0000-0000-0000-000000000004', 'Diana Rios',     'diana.rios@lab.example',    '$2a$12$placeholderHashReplaceWithRealBCryptHash', 'MEMBER',   'ACTIVE'),
('00000000-0000-0000-0000-000000000005', 'Mario Castillo', 'mario.castillo@lab.example','$2a$12$placeholderHashReplaceWithRealBCryptHash', 'REVIEWER', 'ACTIVE');

-- customers
INSERT INTO customers (id, name, contact_email, phone, city, region, registered_at) VALUES
('CLI-001', 'Lacteos del Caribe S.A.',   'contacto@lacteoscaribe.example',  '6055550101', 'Cartagena',    'Caribe',   '2025-03-10'),
('CLI-002', 'Alimentos Andinos Ltda.',   'ventas@alimentosandinos.example', '6015550102', 'Bogota',       'Andina',   '2025-06-22'),
('CLI-003', 'Quesos La Sabana',          'info@quesoslasabana.example',     '6015550103', 'Cota',         'Andina',   '2026-09-15'),
('CLI-004', 'Industrias del Pacifico',   'lab@indpacifico.example',         '6025550104', 'Cali',         'Pacifico', '2026-10-05'),
('CLI-005', 'Frigorifico Costa Norte',   'calidad@costanorte.example',      '6055550105', 'Barranquilla', 'Caribe',   '2024-11-30'),
('CLI-006', 'Nutri Valle S.A.S.',        'hola@nutrivalle.example',         '6025550106', 'Cali',         'Pacifico', '2026-11-12');

-- batches
INSERT INTO batches (batch_code, customer_id, produced_date, units) VALUES
('LOTE-2026-001', 'CLI-001', '2026-10-28', 5000),
('LOTE-2026-005', 'CLI-001', '2026-11-08', 3200),
('LOTE-2026-008', 'CLI-005', '2026-11-10', 1800),
('LOTE-2026-011', 'CLI-004', '2026-11-14', 4000),
('LOTE-2026-014', 'CLI-002', '2026-11-01', 2500),
('LOTE-2026-017', 'CLI-002', '2026-11-11', 2100),
('LOTE-2026-020', 'CLI-003', '2026-11-06', 900),
('LOTE-2026-023', 'CLI-005', '2026-11-15', 1200);

-- samples (MUE-001..003 son las muestras de la Actividad 3)
INSERT INTO samples (id, product_name, batch_code, received_date, status) VALUES
('MUE-001', 'Leche entera UHT',   'LOTE-2026-001', '2026-11-02', 'ANALYZED'),
('MUE-002', 'Yogurt natural',     'LOTE-2026-014', '2026-11-05', 'IN_ANALYSIS'),
('MUE-003', 'Queso campesino',    'LOTE-2026-020', '2026-11-10', 'RECEIVED'),
('MUE-004', 'Leche entera UHT',   'LOTE-2026-001', '2026-11-03', 'ANALYZED'),
('MUE-005', 'Leche entera UHT',   'LOTE-2026-005', '2026-11-12', 'ANALYZED'),
('MUE-006', 'Yogurt natural',     'LOTE-2026-017', '2026-11-15', 'IN_ANALYSIS'),
('MUE-007', 'Queso campesino',    'LOTE-2026-008', '2026-11-18', 'ANALYZED'),
('MUE-008', 'Jugo de naranja',    'LOTE-2026-011', '2026-11-20', 'ANALYZED'),
('MUE-009', 'Carne molida de res','LOTE-2026-023', '2026-11-22', 'ANALYZED'),
('MUE-010', 'Jugo de naranja',    'LOTE-2026-011', '2026-11-25', 'RECEIVED');

-- test_types (condiciones minimas / maximas segun el tipo de ensayo)
INSERT INTO test_types (id, code, name, unit, min_required, max_allowed, price) VALUES
(1, 'MIC-01',  'Microbiological count', 'UFC/g', NULL,  100000.000, 120000.00),
(2, 'PH-01',   'pH measurement',        'pH',    4.000, 7.000,      35000.00),
(3, 'FAT-01',  'Fat content',           '%',     2.500, NULL,       60000.00),
(4, 'PROT-01', 'Protein content',       '%',     2.900, NULL,       75000.00),
(5, 'HUM-01',  'Moisture',              '%',     NULL,  80.000,     45000.00);

-- tests (ensayos). Una misma muestra se reutiliza en varios ensayos.
INSERT INTO tests (id, sample_id, test_type_id, analyst_id, performed_at, result, fee) VALUES
(1,  'MUE-001', 1, '00000000-0000-0000-0000-000000000003', '2026-11-03', 'PASSED',  120000.00),
(2,  'MUE-001', 2, '00000000-0000-0000-0000-000000000003', '2026-11-03', 'PASSED',   35000.00),
(3,  'MUE-001', 3, '00000000-0000-0000-0000-000000000004', '2026-11-04', 'PASSED',   60000.00),
(4,  'MUE-004', 1, '00000000-0000-0000-0000-000000000004', '2026-11-05', 'PASSED',  120000.00),
(5,  'MUE-004', 4, '00000000-0000-0000-0000-000000000003', '2026-11-06', 'PASSED',   75000.00),
(6,  'MUE-002', 1, '00000000-0000-0000-0000-000000000003', '2026-11-07', 'FAILED',  120000.00),
(7,  'MUE-002', 2, '00000000-0000-0000-0000-000000000004', '2026-11-07', 'PASSED',   35000.00),
(8,  'MUE-003', 5, '00000000-0000-0000-0000-000000000004', '2026-11-12', 'PENDING',  45000.00),
(9,  'MUE-005', 3, '00000000-0000-0000-0000-000000000003', '2026-11-13', 'PASSED',   60000.00),
(10, 'MUE-005', 4, '00000000-0000-0000-0000-000000000004', '2026-11-14', 'PASSED',   75000.00),
(11, 'MUE-006', 1, '00000000-0000-0000-0000-000000000003', '2026-11-16', 'PENDING', 120000.00),
(12, 'MUE-007', 5, '00000000-0000-0000-0000-000000000004', '2026-11-19', 'PASSED',   45000.00),
(13, 'MUE-007', 3, '00000000-0000-0000-0000-000000000003', '2026-11-19', 'FAILED',   60000.00),
(14, 'MUE-008', 2, '00000000-0000-0000-0000-000000000004', '2026-11-21', 'PASSED',   35000.00),
(15, 'MUE-008', 1, '00000000-0000-0000-0000-000000000003', '2026-11-21', 'PASSED',  120000.00),
(16, 'MUE-009', 1, '00000000-0000-0000-0000-000000000004', '2026-11-23', 'PASSED',  120000.00),
(17, 'MUE-009', 4, '00000000-0000-0000-0000-000000000003', '2026-11-24', 'PASSED',   75000.00),
(18, 'MUE-010', 2, '00000000-0000-0000-0000-000000000004', '2026-11-26', 'PENDING',  35000.00);

-- measurements (medidas que aparecen en el informe final)
INSERT INTO measurements (id, test_id, parameter, measured_value, unit) VALUES
(1,  1,  'Recuento aerobios mesofilos', 850.0000, 'UFC/g'),
(2,  2,  'pH',                          6.6000,   'pH'),
(3,  3,  'Grasa total',                 3.2000,   '%'),
(4,  4,  'Recuento aerobios mesofilos', 910.0000, 'UFC/g'),
(5,  5,  'Proteina total',              3.1000,   '%'),
(6,  6,  'Recuento aerobios mesofilos', 250000.0000, 'UFC/g'),
(7,  7,  'pH',                          4.3000,   'pH'),
(8,  9,  'Grasa total',                 3.4000,   '%'),
(9,  10, 'Proteina total',              3.0000,   '%'),
(10, 12, 'Humedad',                     52.0000,  '%'),
(11, 13, 'Grasa total',                 1.9000,   '%'),
(12, 14, 'pH',                          4.2000,   'pH');

-- certificates (certificado por lote; firmado por el director)
INSERT INTO certificates (id, batch_code, issued_at, signed_by, status) VALUES
(1, 'LOTE-2026-001', '2026-11-10', '00000000-0000-0000-0000-000000000005', 'SIGNED'),
(2, 'LOTE-2026-005', '2026-11-16', '00000000-0000-0000-0000-000000000005', 'SIGNED'),
(3, 'LOTE-2026-011', '2026-11-27', NULL,                                   'DRAFT');
