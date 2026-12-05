-- Actividad 4: esquema relacional del CEA Laboratorio de Control de Calidad
-- Ejecutar sobre la misma base crud_usuarios, después del backup de Actividad 3.
USE crud_usuarios;

CREATE TABLE IF NOT EXISTS test_types (
 id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL UNIQUE,
 description VARCHAR(255), min_value DECIMAL(12,3), max_value DECIMAL(12,3), unit VARCHAR(30)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS laboratory_tests (
 id VARCHAR(36) PRIMARY KEY, sample_id VARCHAR(36) NOT NULL, test_type_id INT NOT NULL,
 performed_at DATETIME NOT NULL, result VARCHAR(500), passed BOOLEAN NOT NULL,
 CONSTRAINT fk_test_sample FOREIGN KEY(sample_id) REFERENCES samples(id),
 CONSTRAINT fk_test_type FOREIGN KEY(test_type_id) REFERENCES test_types(id),
 INDEX idx_test_sample(sample_id), INDEX idx_test_date(performed_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS measurements (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, test_id VARCHAR(36) NOT NULL, measure_name VARCHAR(100) NOT NULL,
 measured_value DECIMAL(12,3) NOT NULL, unit VARCHAR(30) NOT NULL, observation VARCHAR(500),
 CONSTRAINT fk_measure_test FOREIGN KEY(test_id) REFERENCES laboratory_tests(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS quality_certificates (
 id VARCHAR(36) PRIMARY KEY, batch_code VARCHAR(50) NOT NULL, issued_at DATETIME NOT NULL,
 director_signature VARCHAR(150) NOT NULL, status ENUM('VALID','REVOKED') NOT NULL DEFAULT 'VALID',
 INDEX idx_certificate_batch(batch_code)
) ENGINE=InnoDB;

INSERT IGNORE INTO test_types(name,description,min_value,max_value,unit) VALUES
 ('Acidez','Control de acidez del producto',6.0,7.0,'pH'),
 ('Temperatura','Control de temperatura de conservación',2.0,8.0,'°C'),
 ('Densidad','Control de densidad',1.0,1.1,'g/ml');

INSERT IGNORE INTO laboratory_tests(id,sample_id,test_type_id,performed_at,result,passed) VALUES
 ('ENS-001','MUE-001',1,'2026-11-03 09:00:00','pH 6.5',1),
 ('ENS-002','MUE-001',2,'2026-11-03 10:00:00','Temperatura 5.0 °C',1),
 ('ENS-003','MUE-002',1,'2026-11-06 11:00:00','pH 5.4',0);

INSERT IGNORE INTO measurements(test_id,measure_name,measured_value,unit,observation) VALUES
 ('ENS-001','Acidez',6.5,'pH','Dentro del rango'),
 ('ENS-002','Temperatura',5.0,'°C','Dentro del rango'),
 ('ENS-003','Acidez',5.4,'pH','Fuera del rango establecido');

INSERT IGNORE INTO quality_certificates(id,batch_code,issued_at,director_signature,status) VALUES
 ('CERT-001','LOTE-2026-001','2026-11-04 12:00:00','Director de laboratorio - DEMO','VALID');
