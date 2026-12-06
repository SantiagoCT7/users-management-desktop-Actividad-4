package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportUseCase;
import com.jcaa.usersmanagement.application.port.in.RunLabReportUseCase;
import com.jcaa.usersmanagement.application.service.dto.query.LabReportRequest;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.ReportResult;

/** Input adapter (console) -> input ports of the report use cases. */
public final class ReportController {

  private final RunLabReportUseCase runLabReportUseCase;
  private final ExportReportUseCase exportReportUseCase;
  private final NotifyReportUseCase notifyReportUseCase;
  private final String defaultRecipientEmail;
  private final String defaultRecipientName;

  public ReportController(
      final RunLabReportUseCase runLabReportUseCase,
      final ExportReportUseCase exportReportUseCase,
      final NotifyReportUseCase notifyReportUseCase,
      final String defaultRecipientEmail,
      final String defaultRecipientName) {
    this.runLabReportUseCase = runLabReportUseCase;
    this.exportReportUseCase = exportReportUseCase;
    this.notifyReportUseCase = notifyReportUseCase;
    this.defaultRecipientEmail = defaultRecipientEmail;
    this.defaultRecipientName = defaultRecipientName;
  }

  public ReportResult run(final LabReportRequest request) {
    return runLabReportUseCase.execute(request);
  }

  public ExportedReport export(final ReportResult result, final ExportFormat format) {
    return exportReportUseCase.execute(result, format);
  }

  public NotificationOutcome notify(final ExportedReport report, final String destinationEmail) {
    final String email = destinationEmail.isBlank() ? defaultRecipientEmail : destinationEmail;
    final String name = destinationEmail.isBlank() ? defaultRecipientName : destinationEmail;
    return notifyReportUseCase.execute(report, email, name);
  }

  /** Test account configured in {@code report.notification.to} (empty when not configured). */
  public String defaultRecipientEmail() {
    return defaultRecipientEmail;
  }
}
