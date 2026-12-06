package com.jcaa.usersmanagement.domain.exception;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;

public final class ReportExportException extends DomainException {

  private static final String MESSAGE_WRITE = "The %s file could not be written. Detail: %s";
  private static final String MESSAGE_FORMAT = "There is no exporter registered for the format %s.";

  private ReportExportException(final String message, final Throwable cause) {
    super(message, cause);
  }

  private ReportExportException(final String message) {
    super(message);
  }

  public static ReportExportException becauseWriteFailed(
      final ExportFormat format, final Throwable cause) {
    final String detail = cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
    return new ReportExportException(String.format(MESSAGE_WRITE, format.getLabel(), detail), cause);
  }

  public static ReportExportException becauseFormatIsNotSupported(final ExportFormat format) {
    return new ReportExportException(String.format(MESSAGE_FORMAT, format));
  }
}
