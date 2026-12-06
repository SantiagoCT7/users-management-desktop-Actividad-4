package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.session.ReportSession;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import java.util.Optional;

/**
 * Exports the last query result to the format chosen by the user (Strategy selected by {@link
 * ExportFormat}). The same result can be exported several times, once per format.
 */
public final class ExportReportHandler implements OperationHandler {

  private final ReportController reportController;
  private final ReportSession session;
  private final ConsoleIO console;
  private final OperationHandler notifyHandler;

  public ExportReportHandler(
      final ReportController reportController,
      final ReportSession session,
      final ConsoleIO console,
      final OperationHandler notifyHandler) {
    this.reportController = reportController;
    this.session = session;
    this.console = console;
    this.notifyHandler = notifyHandler;
  }

  @Override
  public void handle() {
    final Optional<ReportResult> result = session.lastResult();
    if (result.isEmpty()) {
      console.println("  There is no result to export. Run one of the queries first (options 12-16).");
      return;
    }
    final Optional<ExportFormat> format = askFormat(result.get());
    if (format.isEmpty()) {
      console.println("  Export cancelled.");
      return;
    }
    try {
      final ExportedReport exported = reportController.export(result.get(), format.get());
      session.storeExport(exported);
      console.println("  Export status : OK");
      console.println("  Format        : " + exported.format().getLabel());
      console.println("  Records       : " + exported.recordCount());
      console.println("  File          : " + exported.file());
      offerNotification();
    } catch (final ReportExportException exception) {
      console.println("  Export status : FAILED - " + exception.getMessage());
    }
  }

  private Optional<ExportFormat> askFormat(final ReportResult result) {
    console.println();
    console.println("  Export '" + result.title() + "' (" + result.recordCount() + " record(s))");
    for (final ExportFormat format : ExportFormat.values()) {
      console.printf("    [%d] %s (.%s)%n", format.getMenuNumber(), format.getLabel(), format.getExtension());
    }
    console.println("    [0] Cancel");
    final int choice = console.readInt("  Format: ");
    return ExportFormat.fromMenuNumber(choice);
  }

  private void offerNotification() {
    final String answer = console.readOptional("\n  Send the e-mail notification now? [y/N]: ");
    if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
      notifyHandler.handle();
    }
  }
}
