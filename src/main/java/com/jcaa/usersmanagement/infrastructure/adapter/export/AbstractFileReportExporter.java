package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

/**
 * Base of the concrete strategies: it owns the common work (output folder, file name, writing the
 * bytes and error translation) so each exporter only implements {@link #render(ReportResult)}.
 */
public abstract class AbstractFileReportExporter implements ReportExporter {

  private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

  @Override
  public final Path export(final ReportResult result, final Path outputDirectory) {
    try {
      Files.createDirectories(outputDirectory);
      final Path file = outputDirectory.resolve(fileName(result));
      Files.write(file, render(result));
      return file;
    } catch (final IOException exception) {
      throw ReportExportException.becauseWriteFailed(format(), exception);
    }
  }

  /** Builds the complete content of the file in the target format. */
  protected abstract byte[] render(ReportResult result) throws IOException;

  private String fileName(final ReportResult result) {
    return result.code()
        + "_"
        + result.generatedAt().format(FILE_STAMP)
        + "."
        + format().getExtension();
  }
}
