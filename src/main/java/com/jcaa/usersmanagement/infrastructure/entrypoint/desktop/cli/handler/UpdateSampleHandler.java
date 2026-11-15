package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.exception.SampleNotFoundException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.SampleResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.SampleController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.SampleResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.UpdateSampleRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UpdateSampleHandler implements OperationHandler {

  private final SampleController sampleController;
  private final ConsoleIO console;
  private final SampleResponsePrinter printer;

  @Override
  public void handle() {
    final String id           = console.readRequired("Sample code (ID)                                  : ");
    final String productName  = console.readRequired("New product name                                  : ");
    final String batchCode    = console.readRequired("New batch code                                    : ");
    final String receivedDate = console.readRequired("New received date (yyyy-MM-dd)                    : ");
    final String status       = console.readRequired("Status (RECEIVED / IN_ANALYSIS / ANALYZED / DISCARDED): ");

    try {
      final SampleResponse updated =
          sampleController.updateSample(
              new UpdateSampleRequest(id, productName, batchCode, receivedDate, status));
      console.println("\n  Sample updated successfully.");
      printer.print(updated);
    } catch (final SampleNotFoundException exception) {
      console.println("  Not found: " + exception.getMessage());
    }
  }
}
