package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.exception.SampleAlreadyExistsException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.SampleResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.SampleController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CreateSampleRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.SampleResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class CreateSampleHandler implements OperationHandler {

  private final SampleController sampleController;
  private final ConsoleIO console;
  private final SampleResponsePrinter printer;

  @Override
  public void handle() {
    final String id           = console.readRequired("Sample code (ID)             : ");
    final String productName  = console.readRequired("Product name                 : ");
    final String batchCode    = console.readRequired("Batch code                   : ");
    final String receivedDate = console.readRequired("Received date (yyyy-MM-dd)   : ");

    try {
      final SampleResponse created =
          sampleController.createSample(
              new CreateSampleRequest(id, productName, batchCode, receivedDate));
      console.println("\n  Sample created successfully.");
      printer.print(created);
    } catch (final SampleAlreadyExistsException exception) {
      console.println("  Error: " + exception.getMessage());
    }
  }
}
