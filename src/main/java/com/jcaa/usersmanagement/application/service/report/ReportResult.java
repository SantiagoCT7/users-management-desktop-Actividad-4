package com.jcaa.usersmanagement.application.service.report;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public record ReportResult(String queryName, List<String> columns, List<List<Object>> rows, LocalDateTime generatedAt) {
  public ReportResult {
    columns = List.copyOf(columns);
    rows = rows.stream().map(row -> Collections.unmodifiableList(new ArrayList<>(row))).toList();
  }
  public int recordCount() { return rows.size(); }
}
