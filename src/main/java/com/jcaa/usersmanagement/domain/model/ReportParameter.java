package com.jcaa.usersmanagement.domain.model;

/**
 * Describes one filter that a laboratory report accepts (name, label shown in the console, data
 * type, whether it is mandatory and the default value used when the user leaves it blank).
 */
public record ReportParameter(
    String name, String label, Type type, boolean required, String defaultValue) {

  /** Data types a report filter can have. */
  public enum Type {
    TEXT,
    DATE,
    INTEGER,
    DECIMAL
  }

  public static ReportParameter required(final String name, final String label, final Type type) {
    return new ReportParameter(name, label, type, true, "");
  }

  public static ReportParameter optional(
      final String name, final String label, final Type type, final String defaultValue) {
    return new ReportParameter(name, label, type, false, defaultValue);
  }
}
