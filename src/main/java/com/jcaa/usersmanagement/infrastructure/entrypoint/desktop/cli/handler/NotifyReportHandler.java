package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.session.ReportSession;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import java.util.Optional;

/**
 * Sends the "report generated" e-mail. The export result and the notification status are printed
 * separately: if the e-mail fails the exported file is kept and still reported as OK.
 */
public final class NotifyReportHandler implements OperationHandler {

  private final ReportController reportController;
  private final ReportSession session;
  private final ConsoleIO console;

  public NotifyReportHandler(
      final ReportController reportController,
      final ReportSession session,
      final ConsoleIO console) {
    this.reportController = reportController;
    this.session = session;
    this.console = console;
  }

  @Override
  public void handle() {
    final Optional<ExportedReport> export = session.lastExport();
    if (export.isEmpty()) {
      console.println("  There is no exported report yet. Export a query result first (option 17).");
      return;
    }
    final ExportedReport report = export.get();
    console.println();
    console.println("  Export status       : OK (file kept at " + report.file() + ")");

    final String defaultRecipient = reportController.defaultRecipientEmail();
    final String hint = defaultRecipient.isEmpty() ? "" : " [default " + defaultRecipient + "]";
    final String typed = console.readOptional("  Destination e-mail" + hint + ": ");

    final NotificationOutcome outcome = reportController.notify(report, typed);
    if (outcome.sent()) {
      console.println("  Notification status : SENT to " + outcome.destination());
    } else {
      console.println("  Notification status : FAILED - " + outcome.detail());
      console.println("  The exported file was not affected.");
    }
  }
}
