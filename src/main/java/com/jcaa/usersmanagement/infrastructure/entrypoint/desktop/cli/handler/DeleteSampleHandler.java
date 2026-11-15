package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.exception.SampleNotFoundException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.SampleController;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class DeleteSampleHandler implements OperationHandler {

  private final SampleController sampleController;
  private final ConsoleIO console;

  @Override
  public void handle() {
    final String id = console.readRequired("Sample code (ID) to delete: ");
    try {
      sampleController.deleteSample(id);
      console.println("  Sample deleted successfully.");
    } catch (final SampleNotFoundException exception) {
      console.println("  Not found: " + exception.getMessage());
    }
  }
}
