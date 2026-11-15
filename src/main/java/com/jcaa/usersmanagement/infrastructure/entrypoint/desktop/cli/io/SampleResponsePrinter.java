package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.SampleResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class SampleResponsePrinter {

  private static final String SEPARATOR = "-".repeat(52);
  private static final String ROW_FORMAT = "  %-14s : %s%n";

  private final ConsoleIO console;

  public void print(final SampleResponse response) {
    console.println(SEPARATOR);
    console.printf(ROW_FORMAT, "Code (ID)",     response.id());
    console.printf(ROW_FORMAT, "Product",       response.productName());
    console.printf(ROW_FORMAT, "Batch",         response.batchCode());
    console.printf(ROW_FORMAT, "Received date", response.receivedDate());
    console.printf(ROW_FORMAT, "Status",        response.status());
    console.println(SEPARATOR);
  }

  public void printList(final List<SampleResponse> samples) {
    if (samples.isEmpty()) {
      console.println("  No samples found.");
      return;
    }
    console.printf("%n  Total: %d sample(s)%n", samples.size());
    samples.forEach(this::print);
  }
}
