package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.LaboratoryQueryPort;
import com.jcaa.usersmanagement.application.service.report.ReportResult;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/** Consultas de reportes del CEA ejecutadas con JDBC y PreparedStatement. */
public final class LaboratoryQueryJdbcAdapter implements LaboratoryQueryPort {
  private static final Map<Integer, String> NAMES = Map.of(
      1, "Ensayos realizados por lote", 2, "Medidas registradas por ensayo",
      3, "Cantidad de ensayos por tipo", 4, "Ensayos que no cumplen los criterios",
      5, "Certificados emitidos por lote");
  private final Connection connection;
  public LaboratoryQueryJdbcAdapter(Connection connection) { this.connection = Objects.requireNonNull(connection); }

  @Override public ReportResult execute(int number, String filter) {
    String sql = switch (number) {
      case 1 -> "SELECT s.batch_code AS lote, s.product_name AS producto, s.id AS codigo_muestra, " +
          "t.id AS ensayo, tt.name AS tipo_ensayo, t.performed_at AS fecha, t.result AS resultado " +
          "FROM samples s JOIN laboratory_tests t ON t.sample_id=s.id JOIN test_types tt ON tt.id=t.test_type_id " +
          "WHERE s.batch_code=? ORDER BY t.performed_at DESC";
      case 2 -> "SELECT t.id AS ensayo, s.id AS muestra, m.measure_name AS medida, m.measured_value AS valor, " +
          "m.unit AS unidad, m.observation AS observacion FROM measurements m " +
          "JOIN laboratory_tests t ON t.id=m.test_id JOIN samples s ON s.id=t.sample_id WHERE t.id=? ORDER BY m.id";
      case 3 -> "SELECT tt.name AS tipo_ensayo, COUNT(t.id) AS cantidad_ensayos, " +
          "SUM(CASE WHEN t.passed=1 THEN 1 ELSE 0 END) AS satisfactorios, " +
          "SUM(CASE WHEN t.passed=0 THEN 1 ELSE 0 END) AS no_satisfactorios " +
          "FROM test_types tt LEFT JOIN laboratory_tests t ON t.test_type_id=tt.id " +
          "GROUP BY tt.id, tt.name ORDER BY cantidad_ensayos DESC";
      case 4 -> "SELECT s.batch_code AS lote, s.product_name AS producto, s.id AS muestra, " +
          "t.id AS ensayo, tt.name AS tipo_ensayo, t.performed_at AS fecha, t.result AS resultado " +
          "FROM laboratory_tests t JOIN samples s ON s.id=t.sample_id JOIN test_types tt ON tt.id=t.test_type_id " +
          "WHERE s.batch_code=? AND t.passed=0 ORDER BY t.performed_at DESC";
      case 5 -> "SELECT c.id AS certificado, c.batch_code AS lote, c.issued_at AS fecha_emision, " +
          "c.director_signature AS firma_director, c.status AS estado " +
          "FROM quality_certificates c WHERE c.batch_code=? ORDER BY c.issued_at DESC";
      default -> throw new IllegalArgumentException("Consulta inválida. Selecciona una opción entre 1 y 5.");
    };
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      if (number != 3) {
        if (filter == null || filter.isBlank()) throw new IllegalArgumentException("Esta consulta requiere un filtro.");
        statement.setString(1, filter.trim());
      }
      try (ResultSet rs = statement.executeQuery()) {
        ResultSetMetaData md = rs.getMetaData(); int count = md.getColumnCount();
        List<String> columns = new ArrayList<>(); for (int i=1;i<=count;i++) columns.add(md.getColumnLabel(i));
        List<List<Object>> rows = new ArrayList<>();
        while (rs.next()) { List<Object> row = new ArrayList<>(); for (int i=1;i<=count;i++) row.add(rs.getObject(i)); rows.add(row); }
        return new ReportResult(NAMES.get(number), columns, rows, LocalDateTime.now());
      }
    } catch (SQLException e) { throw new IllegalStateException("No fue posible consultar la base remota: " + e.getMessage(), e); }
  }
}
