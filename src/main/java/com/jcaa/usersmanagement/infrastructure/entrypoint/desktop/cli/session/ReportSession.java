package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.session;

import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.util.Optional;

/**
 * Keeps, for the current console session, the last query result and the last exported file so the
 * menu options "export" and "notify" can work on them.
 */
public final class ReportSession {

  private ReportResult lastResult;
  private ExportedReport lastExport;

  public void storeResult(final ReportResult result) {
    this.lastResult = result;
    this.lastExport = null; // an export belongs to the result it was generated from
  }

  public void storeExport(final ExportedReport export) {
    this.lastExport = export;
  }

  public Optional<ReportResult> lastResult() {
    return Optional.ofNullable(lastResult);
  }

  public Optional<ExportedReport> lastExport() {
    return Optional.ofNullable(lastExport);
  }
}
