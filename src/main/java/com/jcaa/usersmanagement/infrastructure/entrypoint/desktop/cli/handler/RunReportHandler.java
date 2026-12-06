package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.query.LabReportRequest;
import com.jcaa.usersmanagement.domain.enums.LabReportType;
import com.jcaa.usersmanagement.domain.exception.InvalidReportParameterException;
import com.jcaa.usersmanagement.domain.exception.ReportQueryException;
import com.jcaa.usersmanagement.domain.model.ReportParameter;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportResultPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.session.ReportSession;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Console handler shared by the five CEA queries: asks for the filters declared by the {@link
 * LabReportType}, runs the query through the controller and prints the table.
 */
public final class RunReportHandler implements OperationHandler {

  private final LabReportType type;
  private final ReportController reportController;
  private final ReportSession session;
  private final ConsoleIO console;
  private final ReportResultPrinter printer;
  private final OperationHandler exportHandler;

  public RunReportHandler(
      final LabReportType type,
      final ReportController reportController,
      final ReportSession session,
      final ConsoleIO console,
      final ReportResultPrinter printer,
      final OperationHandler exportHandler) {
    this.type = type;
    this.reportController = reportController;
    this.session = session;
    this.console = console;
    this.printer = printer;
    this.exportHandler = exportHandler;
  }

  @Override
  public void handle() {
    console.println();
    console.println("  Query " + type.getNumber() + ": " + type.getTitle());
    console.println("  CEA statement: " + type.getOriginalStatement());

    final Map<String, String> arguments = askFilters();
    try {
      final ReportResult result =
          reportController.run(new LabReportRequest(type, arguments));
      session.storeResult(result);
      printer.print(result);
      offerExport();
    } catch (final InvalidReportParameterException exception) {
      console.println("  Invalid filter: " + exception.getMessage());
    } catch (final ReportQueryException exception) {
      console.println("  [DATABASE ERROR] " + exception.getMessage());
      console.println("  Nothing was changed. Check the db.* settings and try again.");
      console.println("  Returning to the main menu.");
    }
  }

  private Map<String, String> askFilters() {
    final Map<String, String> arguments = new LinkedHashMap<>();
    for (final ReportParameter parameter : type.getParameters()) {
      final String value =
          parameter.required()
              ? console.readRequired("  " + parameter.label() + ": ")
              : console.readOptional(
                  "  " + parameter.label() + defaultHint(parameter) + ": ");
      arguments.put(parameter.name(), value);
    }
    return arguments;
  }

  private static String defaultHint(final ReportParameter parameter) {
    return parameter.defaultValue().isEmpty() ? "" : " [default " + parameter.defaultValue() + "]";
  }

  private void offerExport() {
    final String answer = console.readOptional("\n  Export this result now? [y/N]: ");
    if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
      exportHandler.handle();
    }
  }
}
