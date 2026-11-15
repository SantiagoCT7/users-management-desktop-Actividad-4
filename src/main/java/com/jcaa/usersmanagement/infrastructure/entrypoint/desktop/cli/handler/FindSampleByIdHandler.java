package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.exception.SampleNotFoundException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.SampleResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.SampleController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.SampleResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class FindSampleByIdHandler implements OperationHandler {

  private final SampleController sampleController;
  private final ConsoleIO console;
  private final SampleResponsePrinter printer;

  @Override
  public void handle() {
    final String id = console.readRequired("Sample code (ID): ");
    try {
      final SampleResponse sample = sampleController.findSampleById(id);
      printer.print(sample);
    } catch (final SampleNotFoundException exception) {
      console.println("  Not found: " + exception.getMessage());
    }
  }
}
