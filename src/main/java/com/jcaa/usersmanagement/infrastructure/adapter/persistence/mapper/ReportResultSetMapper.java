package com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper;

import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Converts any JDBC {@link ResultSet} into the neutral {@link ReportResult} used by exporters. */
public final class ReportResultSetMapper {

  private ReportResultSetMapper() {}

  public static ReportResult toReportResult(
      final String code,
      final String title,
      final Map<String, String> parameters,
      final ResultSet resultSet)
      throws SQLException {
    final ResultSetMetaData metaData = resultSet.getMetaData();
    final int columnCount = metaData.getColumnCount();

    final List<String> columns = new ArrayList<>(columnCount);
    for (int index = 1; index <= columnCount; index++) {
      columns.add(metaData.getColumnLabel(index));
    }

    final List<List<Object>> rows = new ArrayList<>();
    while (resultSet.next()) {
      final List<Object> row = new ArrayList<>(columnCount);
      for (int index = 1; index <= columnCount; index++) {
        row.add(normalize(resultSet.getObject(index)));
      }
      rows.add(row);
    }
    return new ReportResult(code, title, parameters, columns, rows, LocalDateTime.now());
  }

  /** Maps legacy java.sql types to java.time so exporters do not depend on JDBC classes. */
  private static Object normalize(final Object value) {
    if (value instanceof java.sql.Date date) {
      return date.toLocalDate();
    }
    if (value instanceof Timestamp timestamp) {
      return timestamp.toLocalDateTime();
    }
    return value;
  }
}
