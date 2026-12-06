-- =====================================================================
-- Consultas de la Actividad 4 con valores de ejemplo (para probarlas a mano en el cliente SQL).
-- La aplicacion ejecuta estas mismas sentencias con PreparedStatement (los ? son los filtros).
-- Codigo fuente: infrastructure/adapter/persistence/repository/LabReportQueryJdbcAdapter.java
-- =====================================================================

-- Consulta 1 - #1 Lista de todos los clientes registrados en el sistema
-- Filtro: region (vacio = todas). Ejemplo: 'Caribe'
SELECT c.id AS customer_id, c.name AS customer_name, c.contact_email, c.phone,
       c.city, c.region, c.registered_at
FROM customers c
WHERE ('Caribe' = '' OR c.region = 'Caribe')
ORDER BY c.name ASC;

-- Consulta 2 - #9 Historial de compras de un cliente especifico (historial de ensayos)
-- Filtro: customer_id. Cruza 5 tablas.
SELECT t.performed_at, s.id AS sample_id, s.product_name, s.batch_code,
       tt.name AS test_type, t.result, t.fee
FROM customers c
JOIN batches b     ON b.customer_id = c.id
JOIN samples s     ON s.batch_code = b.batch_code
JOIN tests t       ON t.sample_id = s.id
JOIN test_types tt ON tt.id = t.test_type_id
WHERE c.id = 'CLI-001'
ORDER BY t.performed_at DESC, t.id DESC;

-- Consulta 3 - #23 Detalles de las compras realizadas durante un periodo de tiempo especifico
-- Filtros: from, to (fechas inclusivas). Cruza 4 tablas.
SELECT t.id AS test_id, t.performed_at, s.id AS sample_id, s.product_name,
       tt.name AS test_type, u.name AS analyst, t.result, t.fee
FROM tests t
JOIN samples s     ON s.id = t.sample_id
JOIN test_types tt ON tt.id = t.test_type_id
JOIN users u       ON u.id = t.analyst_id
WHERE t.performed_at BETWEEN '2026-11-10' AND '2026-11-20'
ORDER BY t.performed_at ASC, t.id ASC;

-- Consulta 4 - #8 Detalles de los productos mas vendidos (productos mas ensayados)
-- Filtros: since (fecha desde) y limit. Agregacion: COUNT, SUM.
SELECT s.product_name,
       COUNT(DISTINCT s.id) AS samples,
       COUNT(t.id) AS total_tests,
       SUM(CASE WHEN t.result = 'PASSED' THEN 1 ELSE 0 END) AS passed_tests,
       SUM(t.fee) AS billed_amount
FROM samples s
JOIN tests t ON t.sample_id = s.id
WHERE t.performed_at >= '2026-01-01'
GROUP BY s.product_name
ORDER BY total_tests DESC, billed_amount DESC, s.product_name ASC
LIMIT 5;

-- Consulta 5 - #16 Lista de clientes con compras superiores a cierto monto
-- Filtro: min_amount. Agregacion con GROUP BY + HAVING sobre 4 tablas.
SELECT c.id AS customer_id, c.name AS customer_name, c.city,
       COUNT(t.id) AS total_tests, SUM(t.fee) AS billed_amount
FROM customers c
JOIN batches b ON b.customer_id = c.id
JOIN samples s ON s.batch_code = b.batch_code
JOIN tests t   ON t.sample_id = s.id
GROUP BY c.id, c.name, c.city
HAVING SUM(t.fee) > 250000
ORDER BY billed_amount DESC, c.id ASC;
