package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.nio.file.Path;

/**
 * Strategy contract: every export format (JSON, Excel, PDF) implements this interface and turns a
 * {@link ReportResult} into a file. {@code ExportReportService} selects the strategy at run time.
 */
public interface ReportExporter {

  /** Format handled by this strategy. */
  ExportFormat format();

  /**
   * Writes the result into {@code outputDirectory} and returns the created file.
   *
   * @throws com.jcaa.usersmanagement.domain.exception.ReportExportException if the file cannot be
   *     written
   */
  Path export(ReportResult result, Path outputDirectory);
}
