package com.jcaa.usersmanagement.domain.enums;

import java.util.Optional;

/** File formats a report can be exported to. */
public enum ExportFormat {
  JSON(1, "JSON", "json"),
  EXCEL(2, "Excel", "xlsx"),
  PDF(3, "PDF", "pdf");

  private final int menuNumber;
  private final String label;
  private final String extension;

  ExportFormat(final int menuNumber, final String label, final String extension) {
    this.menuNumber = menuNumber;
    this.label = label;
    this.extension = extension;
  }

  public int getMenuNumber() {
    return menuNumber;
  }

  public String getLabel() {
    return label;
  }

  public String getExtension() {
    return extension;
  }

  public static Optional<ExportFormat> fromMenuNumber(final int number) {
    for (final ExportFormat format : values()) {
      if (format.menuNumber == number) {
        return Optional.of(format);
      }
    }
    return Optional.empty();
  }
}
