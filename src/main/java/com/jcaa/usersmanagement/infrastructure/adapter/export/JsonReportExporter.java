package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** Strategy: exports a {@link ReportResult} as a pretty-printed UTF-8 JSON document. */
public final class JsonReportExporter extends AbstractFileReportExporter {

  @Override
  public ExportFormat format() {
    return ExportFormat.JSON;
  }

  @Override
  protected byte[] render(final ReportResult result) {
    final StringBuilder json = new StringBuilder(1024);
    json.append("{\n");
    json.append("  \"report\": ").append(quote(result.code())).append(",\n");
    json.append("  \"title\": ").append(quote(result.title())).append(",\n");
    json.append("  \"generatedAt\": ")
        .append(quote(result.generatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
        .append(",\n");
    json.append("  \"recordCount\": ").append(result.recordCount()).append(",\n");
    json.append("  \"parameters\": {");
    appendParameters(json, result.parameters());
    json.append("},\n");
    json.append("  \"columns\": [");
    for (int index = 0; index < result.columns().size(); index++) {
      json.append(index == 0 ? "" : ", ").append(quote(result.columns().get(index)));
    }
    json.append("],\n");
    json.append("  \"rows\": [");
    appendRows(json, result);
    json.append("]\n}\n");
    return json.toString().getBytes(StandardCharsets.UTF_8);
  }

  private static void appendParameters(final StringBuilder json, final Map<String, String> parameters) {
    boolean first = true;
    for (final Map.Entry<String, String> entry : parameters.entrySet()) {
      json.append(first ? "\n" : ",\n");
      json.append("    ").append(quote(entry.getKey())).append(": ").append(quote(entry.getValue()));
      first = false;
    }
    if (!first) {
      json.append("\n  ");
    }
  }

  private static void appendRows(final StringBuilder json, final ReportResult result) {
    final List<String> columns = result.columns();
    for (int rowIndex = 0; rowIndex < result.rows().size(); rowIndex++) {
      final List<Object> row = result.rows().get(rowIndex);
      json.append(rowIndex == 0 ? "\n" : ",\n").append("    {");
      for (int column = 0; column < columns.size(); column++) {
        json.append(column == 0 ? "" : ", ")
            .append(quote(columns.get(column)))
            .append(": ")
            .append(value(row.get(column)));
      }
      json.append("}");
    }
    if (!result.rows().isEmpty()) {
      json.append("\n  ");
    }
  }

  private static String value(final Object value) {
    if (value == null) {
      return "null";
    }
    if (value instanceof BigDecimal decimal) {
      return decimal.toPlainString();
    }
    if (value instanceof Number || value instanceof Boolean) {
      return String.valueOf(value);
    }
    if (value instanceof LocalDateTime dateTime) {
      return quote(dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }
    return quote(String.valueOf(value));
  }

  static String quote(final String text) {
    final StringBuilder quoted = new StringBuilder(text.length() + 2).append('"');
    for (int index = 0; index < text.length(); index++) {
      final char character = text.charAt(index);
      switch (character) {
        case '"' -> quoted.append("\\\"");
        case '\\' -> quoted.append("\\\\");
        case '\n' -> quoted.append("\\n");
        case '\r' -> quoted.append("\\r");
        case '\t' -> quoted.append("\\t");
        default -> {
          if (character < 0x20) {
            quoted.append(String.format("\\u%04x", (int) character));
          } else {
            quoted.append(character);
          }
        }
      }
    }
    return quoted.append('"').toString();
  }
}
