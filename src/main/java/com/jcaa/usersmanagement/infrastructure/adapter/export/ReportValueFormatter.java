package com.jcaa.usersmanagement.infrastructure.adapter.export;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Text representation of a cell value, shared by the Excel and PDF exporters. */
final class ReportValueFormatter {

  private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private ReportValueFormatter() {}

  static String text(final Object value) {
    if (value == null) {
      return "";
    }
    if (value instanceof BigDecimal decimal) {
      return decimal.toPlainString();
    }
    if (value instanceof LocalDateTime dateTime) {
      return dateTime.format(DATE_TIME);
    }
    return String.valueOf(value);
  }
}
