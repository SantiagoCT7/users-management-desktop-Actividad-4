package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Context of the Strategy pattern: it receives every registered {@link ReportExporter} and picks
 * the one that matches the format chosen by the user.
 */
public final class ExportReportService implements ExportReportUseCase {

  private final Map<ExportFormat, ReportExporter> exporters = new EnumMap<>(ExportFormat.class);
  private final Path outputDirectory;

  public ExportReportService(final List<ReportExporter> exporters, final Path outputDirectory) {
    for (final ReportExporter exporter : exporters) {
      this.exporters.put(exporter.format(), exporter);
    }
    this.outputDirectory = outputDirectory;
  }

  @Override
  public ExportedReport execute(final ReportResult result, final ExportFormat format) {
    final ReportExporter exporter = exporters.get(format);
    if (exporter == null) {
      throw ReportExportException.becauseFormatIsNotSupported(format);
    }
    final Path file = exporter.export(result, outputDirectory);
    return new ExportedReport(
        result.code(),
        result.title(),
        format,
        file.toAbsolutePath(),
        result.recordCount(),
        result.generatedAt());
  }
}
