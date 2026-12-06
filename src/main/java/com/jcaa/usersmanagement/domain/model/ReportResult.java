package com.jcaa.usersmanagement.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Tabular result produced by one execution of a laboratory query. It is the single input every
 * exporter (JSON, Excel, PDF) transforms into a file.
 *
 * @param code stable identifier of the query (used for file names), e.g. {@code Q2-customer-history}
 * @param title human readable name of the query
 * @param parameters filters used in this execution (label to value); never contains secrets
 * @param columns column names in display order
 * @param rows one list of values per record, same size and order as {@code columns}
 * @param generatedAt moment the query was executed
 */
public record ReportResult(
    String code,
    String title,
    Map<String, String> parameters,
    List<String> columns,
    List<List<Object>> rows,
    LocalDateTime generatedAt) {

  public ReportResult {
    Objects.requireNonNull(code, "code");
    Objects.requireNonNull(title, "title");
    Objects.requireNonNull(generatedAt, "generatedAt");
    parameters = Collections.unmodifiableMap(new LinkedHashMap<>(parameters));
    columns = List.copyOf(columns);
    final List<List<Object>> copy = new ArrayList<>(rows.size());
    for (final List<Object> row : rows) {
      // ArrayList (not List.copyOf) because database values can be null
      copy.add(Collections.unmodifiableList(new ArrayList<>(row)));
    }
    rows = Collections.unmodifiableList(copy);
  }

  public int recordCount() {
    return rows.size();
  }
}
