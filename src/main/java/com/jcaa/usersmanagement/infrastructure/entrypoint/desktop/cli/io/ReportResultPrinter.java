package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.util.ArrayList;
import java.util.List;

/** Prints a {@link ReportResult} as a text table in the console. */
public final class ReportResultPrinter {

  private static final int MAX_COLUMN_WIDTH = 28;
  private static final String EMPTY_VALUE = "-";

  private final ConsoleIO console;

  public ReportResultPrinter(final ConsoleIO console) {
    this.console = console;
  }

  public void print(final ReportResult result) {
    console.println();
    console.println("  " + result.title() + "  [" + result.code() + "]");
    result.parameters().forEach((name, value) -> console.println("    filter " + name + " = " + value));

    if (result.rows().isEmpty()) {
      console.println("  No records found for these filters.");
      return;
    }

    final int[] widths = columnWidths(result);
    final String separator = separator(widths);
    console.println("  " + separator);
    console.println("  " + formatRow(result.columns(), widths));
    console.println("  " + separator);
    for (final List<Object> row : result.rows()) {
      final List<String> cells = new ArrayList<>(row.size());
      for (final Object value : row) {
        cells.add(value == null ? EMPTY_VALUE : String.valueOf(value));
      }
      console.println("  " + formatRow(cells, widths));
    }
    console.println("  " + separator);
    console.printf("  %d record(s)%n", result.recordCount());
  }

  private static int[] columnWidths(final ReportResult result) {
    final int[] widths = new int[result.columns().size()];
    for (int index = 0; index < widths.length; index++) {
      widths[index] = result.columns().get(index).length();
    }
    for (final List<Object> row : result.rows()) {
      for (int index = 0; index < widths.length; index++) {
        final Object value = row.get(index);
        final int length = value == null ? EMPTY_VALUE.length() : String.valueOf(value).length();
        widths[index] = Math.max(widths[index], length);
      }
    }
    for (int index = 0; index < widths.length; index++) {
      widths[index] = Math.min(widths[index], MAX_COLUMN_WIDTH);
    }
    return widths;
  }

  private static String formatRow(final List<String> cells, final int[] widths) {
    final StringBuilder line = new StringBuilder();
    for (int index = 0; index < widths.length; index++) {
      final String cell = cells.get(index);
      final String shown =
          cell.length() > widths[index] ? cell.substring(0, widths[index] - 1) + "~" : cell;
      line.append(String.format("%-" + widths[index] + "s", shown));
      if (index < widths.length - 1) {
        line.append(" | ");
      }
    }
    return line.toString();
  }

  private static String separator(final int[] widths) {
    final StringBuilder line = new StringBuilder();
    for (int index = 0; index < widths.length; index++) {
      line.append("-".repeat(widths[index]));
      if (index < widths.length - 1) {
        line.append("-+-");
      }
    }
    return line.toString();
  }
}
