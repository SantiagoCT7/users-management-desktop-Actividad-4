package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.SampleResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.SampleController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.SampleResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ListSamplesHandler implements OperationHandler {

  private final SampleController sampleController;
  private final SampleResponsePrinter printer;

  @Override
  public void handle() {
    final List<SampleResponse> samples = sampleController.listAllSamples();
    printer.printList(samples);
  }
}
