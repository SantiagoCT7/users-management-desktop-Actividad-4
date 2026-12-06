package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateSampleHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteSampleHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindSampleByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindUserByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ExportReportHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListSamplesHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListUsersHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.LoginHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.NotifyReportHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.RunReportHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateSampleHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportResultPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.SampleResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.UserResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu.MenuOption;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.session.ReportSession;
import com.jcaa.usersmanagement.domain.enums.LabReportType;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.SampleController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UserManagementCli {

  private static final String BANNER =
      """
      ==========================================
           Users Management System
      ==========================================""";

  private static final String MENU_BORDER = "  ==========================================";

  private final UserController userController;
  private final SampleController sampleController;
  private final ReportController reportController;
  private final ConsoleIO console;

  public void start() {
    console.println(BANNER);
    final UserResponsePrinter userPrinter = new UserResponsePrinter(console);
    final SampleResponsePrinter samplePrinter = new SampleResponsePrinter(console);
    runLoop(buildHandlers(userPrinter, samplePrinter, new ReportResultPrinter(console)));
  }

  private void runLoop(final Map<MenuOption, OperationHandler> handlers) {
    boolean running = true;
    while (running) {
      printMenu();
      final int choice = console.readInt("\n  Option: ");
      final Optional<MenuOption> option = MenuOption.fromNumber(choice);

      if (option.isEmpty()) {
        console.println("  Invalid option. Please try again.");
      } else if (option.get() == MenuOption.EXIT) {
        console.println("\n  Goodbye!\n");
        running = false;
      } else {
        executeHandler(handlers, option.get());
      }
    }
  }

  private void executeHandler(
      final Map<MenuOption, OperationHandler> handlers, final MenuOption option) {
    try {
      handlers.get(option).handle();
    } catch (final ConstraintViolationException exception) {
      console.println("  Validation errors:");
      exception.getConstraintViolations()
          .forEach(violation -> console.println("    - " + violation.getMessage()));
    } catch (final RuntimeException exception) {
      console.println("  Unexpected error: " + exception.getMessage());
    }
  }

  private Map<MenuOption, OperationHandler> buildHandlers(
      final UserResponsePrinter userPrinter,
      final SampleResponsePrinter samplePrinter,
      final ReportResultPrinter reportPrinter) {
    // Activity 4: notify <- export <- run (each handler can offer the next step)
    final ReportSession session = new ReportSession();
    final NotifyReportHandler notifyHandler =
        new NotifyReportHandler(reportController, session, console);
    final ExportReportHandler exportHandler =
        new ExportReportHandler(reportController, session, console, notifyHandler);

    return Map.ofEntries(
        Map.entry(MenuOption.LIST_USERS,  new ListUsersHandler(userController, userPrinter)),
        Map.entry(MenuOption.FIND_USER,   new FindUserByIdHandler(userController, console, userPrinter)),
        Map.entry(MenuOption.CREATE_USER, new CreateUserHandler(userController, console, userPrinter)),
        Map.entry(MenuOption.UPDATE_USER, new UpdateUserHandler(userController, console, userPrinter)),
        Map.entry(MenuOption.DELETE_USER, new DeleteUserHandler(userController, console)),
        Map.entry(MenuOption.LOGIN,       new LoginHandler(userController, console, userPrinter)),
        Map.entry(MenuOption.LIST_SAMPLES,  new ListSamplesHandler(sampleController, samplePrinter)),
        Map.entry(MenuOption.FIND_SAMPLE,   new FindSampleByIdHandler(sampleController, console, samplePrinter)),
        Map.entry(MenuOption.CREATE_SAMPLE, new CreateSampleHandler(sampleController, console, samplePrinter)),
        Map.entry(MenuOption.UPDATE_SAMPLE, new UpdateSampleHandler(sampleController, console, samplePrinter)),
        Map.entry(MenuOption.DELETE_SAMPLE, new DeleteSampleHandler(sampleController, console)),
        Map.entry(MenuOption.REPORT_CUSTOMERS,
            reportHandler(LabReportType.CUSTOMERS_BY_REGION, session, reportPrinter, exportHandler)),
        Map.entry(MenuOption.REPORT_CUSTOMER_HISTORY,
            reportHandler(LabReportType.CUSTOMER_TEST_HISTORY, session, reportPrinter, exportHandler)),
        Map.entry(MenuOption.REPORT_TESTS_PERIOD,
            reportHandler(LabReportType.TESTS_BETWEEN_DATES, session, reportPrinter, exportHandler)),
        Map.entry(MenuOption.REPORT_TOP_PRODUCTS,
            reportHandler(LabReportType.MOST_TESTED_PRODUCTS, session, reportPrinter, exportHandler)),
        Map.entry(MenuOption.REPORT_CUSTOMERS_AMOUNT,
            reportHandler(LabReportType.CUSTOMERS_ABOVE_AMOUNT, session, reportPrinter, exportHandler)),
        Map.entry(MenuOption.EXPORT_REPORT, exportHandler),
        Map.entry(MenuOption.NOTIFY_REPORT, notifyHandler));
  }

  private OperationHandler reportHandler(
      final LabReportType type,
      final ReportSession session,
      final ReportResultPrinter printer,
      final OperationHandler exportHandler) {
    return new RunReportHandler(type, reportController, session, console, printer, exportHandler);
  }

  private void printMenu() {
    console.println();
    console.println(MENU_BORDER);
    console.println("    Main Menu");
    console.println(MENU_BORDER);
    for (final MenuOption option : MenuOption.values()) {
      console.printf("    [%d] %s%n", option.getNumber(), option.getDescription());
    }
    console.println(MENU_BORDER);
  }
}