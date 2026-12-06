package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Strategy: exports a {@link ReportResult} as a PDF (A4 landscape) with a title, the filters used
 * and a table whose header repeats on every page.
 *
 * <p>The document is written by hand (PDF 1.4, standard Helvetica fonts, WinAnsi encoding), so no
 * extra library is needed and Spanish accents are supported.
 */
public final class PdfReportExporter extends AbstractFileReportExporter {

  private static final Charset WIN_ANSI = Charset.forName("windows-1252");

  private static final float PAGE_WIDTH = 842f;
  private static final float PAGE_HEIGHT = 595f;
  private static final float MARGIN = 36f;
  private static final float FOOTER_SPACE = 24f;
  private static final float FONT_SIZE = 8f;
  private static final float LINE_HEIGHT = 10f;
  private static final float CELL_PADDING = 3f;
  private static final float MAX_NATURAL_WIDTH = 220f;
  private static final float MIN_COLUMN_WIDTH = 36f;

  /** Helvetica advance widths (1/1000 em) for the ASCII characters 32..126. */
  private static final int[] HELVETICA_WIDTHS = {
    278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584, 278, 333, 278, 278,
    556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 278, 278, 584, 584, 584, 556,
    1015, 667, 667, 722, 722, 667, 611, 778, 722, 278, 500, 667, 556, 833, 722, 778,
    667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 278, 278, 278, 469, 556,
    333, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500, 222, 833, 556, 556,
    556, 556, 333, 500, 278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584
  };
  private static final int DEFAULT_WIDTH = 600;
  private static final float BOLD_FACTOR = 1.08f;

  @Override
  public ExportFormat format() {
    return ExportFormat.PDF;
  }

  @Override
  protected byte[] render(final ReportResult result) throws IOException {
    final List<byte[]> pages = new Layout(result).build();
    return assemble(result, pages);
  }

  // -- page layout -----------------------------------------------------------------------------

  /** Lays the result out on as many pages as needed. */
  private static final class Layout {

    private final ReportResult result;
    private final float[] columnWidths;
    private final List<ByteArrayOutputStream> pages = new ArrayList<>();
    private ByteArrayOutputStream page;
    private float y;

    Layout(final ReportResult result) {
      this.result = result;
      this.columnWidths = computeColumnWidths(result);
    }

    List<byte[]> build() throws IOException {
      startPage();
      drawTitleBlock();
      if (result.rows().isEmpty()) {
        text(MARGIN, y - FONT_SIZE, false, FONT_SIZE + 1, "No records found for these filters.");
        y -= LINE_HEIGHT * 2;
      } else {
        drawRow(result.columns(), true, null);
        for (final List<Object> row : result.rows()) {
          final List<String> cells = new ArrayList<>(row.size());
          for (final Object value : row) {
            cells.add(ReportValueFormatter.text(value));
          }
          final float needed = rowHeight(cells);
          if (y - needed < MARGIN + FOOTER_SPACE) {
            startPage();
            drawRow(result.columns(), true, null);
          }
          drawRow(cells, false, row);
        }
      }
      return finishPages();
    }

    private void startPage() {
      page = new ByteArrayOutputStream();
      pages.add(page);
      y = PAGE_HEIGHT - MARGIN;
    }

    private void drawTitleBlock() throws IOException {
      text(MARGIN, y - 14, true, 14, result.title());
      y -= 22;
      text(MARGIN, y - 9, false, 9, "Query: " + result.code());
      y -= 12;
      text(MARGIN, y - 9, false, 9, "Generated: " + ReportValueFormatter.text(result.generatedAt()));
      y -= 12;
      if (!result.parameters().isEmpty()) {
        final StringBuilder filters = new StringBuilder("Filters: ");
        for (final Map.Entry<String, String> entry : result.parameters().entrySet()) {
          filters.append(entry.getKey()).append(" = ").append(entry.getValue()).append("   ");
        }
        text(MARGIN, y - 9, false, 9, filters.toString().trim());
        y -= 12;
      }
      text(MARGIN, y - 9, false, 9, "Records: " + result.recordCount());
      y -= 18;
    }

    private float rowHeight(final List<String> cells) {
      int maxLines = 1;
      for (int column = 0; column < cells.size(); column++) {
        maxLines =
            Math.max(maxLines, wrap(cells.get(column), columnWidths[column] - 2 * CELL_PADDING, false).size());
      }
      return maxLines * LINE_HEIGHT + 2 * CELL_PADDING;
    }

    private void drawRow(final List<String> cells, final boolean header, final List<Object> raw)
        throws IOException {
      final List<List<String>> wrapped = new ArrayList<>();
      int maxLines = 1;
      for (int column = 0; column < cells.size(); column++) {
        final List<String> lines = wrap(cells.get(column), columnWidths[column] - 2 * CELL_PADDING, header);
        wrapped.add(lines);
        maxLines = Math.max(maxLines, lines.size());
      }
      final float height = maxLines * LINE_HEIGHT + 2 * CELL_PADDING;
      final float top = y;
      float x = MARGIN;
      for (int column = 0; column < cells.size(); column++) {
        final float width = columnWidths[column];
        if (header) {
          write("0.85 0.89 0.95 rg " + n(x) + " " + n(top - height) + " " + n(width) + " " + n(height) + " re f\n");
        }
        write("0 g 0.6 G 0.5 w " + n(x) + " " + n(top - height) + " " + n(width) + " " + n(height) + " re S\n");
        final boolean rightAligned = !header && raw != null && raw.get(column) instanceof Number;
        float lineTop = top - CELL_PADDING;
        for (final String line : wrapped.get(column)) {
          final float textX =
              rightAligned ? x + width - CELL_PADDING - textWidth(line, false) : x + CELL_PADDING;
          text(textX, lineTop - FONT_SIZE + 1, header, FONT_SIZE, line);
          lineTop -= LINE_HEIGHT;
        }
        x += width;
      }
      y -= height;
    }

    private List<byte[]> finishPages() throws IOException {
      final List<byte[]> contents = new ArrayList<>();
      final int total = pages.size();
      for (int index = 0; index < total; index++) {
        page = pages.get(index);
        text(MARGIN, 20, false, 8, "Laboratory quality control - " + result.code());
        final String label = "Page " + (index + 1) + " of " + total;
        text(PAGE_WIDTH - MARGIN - textWidth(label, false) * 8 / FONT_SIZE, 20, false, 8, label);
        contents.add(page.toByteArray());
      }
      return contents;
    }

    // -- drawing primitives ---------------------------------------------------------------------

    private void text(final float x, final float baseline, final boolean bold, final float size, final String value)
        throws IOException {
      write("BT /" + (bold ? "F2" : "F1") + " " + n(size) + " Tf " + n(x) + " " + n(baseline) + " Td (");
      for (final byte b : value.getBytes(WIN_ANSI)) {
        if (b == '(' || b == ')' || b == '\\') {
          page.write('\\');
          page.write(b);
        } else if (b >= 0 && b < 32) {
          page.write(' ');
        } else {
          page.write(b);
        }
      }
      write(") Tj ET\n");
    }

    private void write(final String operators) throws IOException {
      page.write(operators.getBytes(WIN_ANSI));
    }
  }

  // -- text metrics and wrapping ---------------------------------------------------------------

  private static float[] computeColumnWidths(final ReportResult result) {
    final int columns = result.columns().size();
    final float[] widths = new float[columns];
    float total = 0;
    for (int column = 0; column < columns; column++) {
      float natural = textWidth(result.columns().get(column), true);
      for (final List<Object> row : result.rows()) {
        natural = Math.max(natural, textWidth(ReportValueFormatter.text(row.get(column)), false));
      }
      widths[column] = Math.min(natural, MAX_NATURAL_WIDTH) + 2 * CELL_PADDING + 2;
      total += widths[column];
    }
    final float available = PAGE_WIDTH - 2 * MARGIN;
    if (total > available) {
      float adjusted = 0;
      for (int column = 0; column < columns; column++) {
        widths[column] = Math.max(widths[column] * available / total, MIN_COLUMN_WIDTH);
        adjusted += widths[column];
      }
      if (adjusted > available) {
        for (int column = 0; column < columns; column++) {
          widths[column] = widths[column] * available / adjusted;
        }
      }
    }
    return widths;
  }

  private static float textWidth(final String text, final boolean bold) {
    float units = 0;
    for (int index = 0; index < text.length(); index++) {
      final char character = text.charAt(index);
      units += character >= 32 && character <= 126 ? HELVETICA_WIDTHS[character - 32] : DEFAULT_WIDTH;
    }
    return units / 1000f * FONT_SIZE * (bold ? BOLD_FACTOR : 1f);
  }

  /** Splits a cell text into lines that fit {@code maxWidth}, breaking long words if needed. */
  private static List<String> wrap(final String text, final float maxWidth, final boolean bold) {
    final List<String> lines = new ArrayList<>();
    for (final String paragraph : text.split("\\R", -1)) {
      StringBuilder current = new StringBuilder();
      for (final String word : paragraph.split(" ", -1)) {
        final String candidate = current.length() == 0 ? word : current + " " + word;
        if (textWidth(candidate, bold) <= maxWidth) {
          current = new StringBuilder(candidate);
          continue;
        }
        if (current.length() > 0) {
          lines.add(current.toString());
          current = new StringBuilder();
        }
        String rest = word;
        while (textWidth(rest, bold) > maxWidth && rest.length() > 1) {
          int cut = rest.length() - 1;
          while (cut > 1 && textWidth(rest.substring(0, cut), bold) > maxWidth) {
            cut--;
          }
          lines.add(rest.substring(0, cut));
          rest = rest.substring(cut);
        }
        current = new StringBuilder(rest);
      }
      lines.add(current.toString());
    }
    return lines;
  }

  private static String n(final float value) {
    return String.format(Locale.ROOT, "%.2f", value);
  }

  // -- PDF file structure ----------------------------------------------------------------------

  private static byte[] assemble(final ReportResult result, final List<byte[]> contents)
      throws IOException {
    final int pageCount = contents.size();
    final List<byte[]> objects = new ArrayList<>();

    objects.add(ascii("<< /Type /Catalog /Pages 2 0 R >>")); // 1
    final StringBuilder kids = new StringBuilder();
    for (int index = 0; index < pageCount; index++) {
      kids.append(6 + 2 * index).append(" 0 R ");
    }
    objects.add(ascii("<< /Type /Pages /Kids [" + kids.toString().trim() + "] /Count " + pageCount + " >>")); // 2
    objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>")); // 3
    objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>")); // 4
    objects.add(info(result)); // 5
    for (int index = 0; index < pageCount; index++) {
      final int contentId = 7 + 2 * index;
      objects.add(
          ascii(
              "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + n(PAGE_WIDTH) + " " + n(PAGE_HEIGHT)
                  + "] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + contentId + " 0 R >>"));
      objects.add(stream(contents.get(index)));
    }

    final ByteArrayOutputStream file = new ByteArrayOutputStream();
    file.write(ascii("%PDF-1.4\n"));
    file.write(new byte[] {'%', (byte) 0xE2, (byte) 0xE3, (byte) 0xCF, (byte) 0xD3, '\n'});
    final int[] offsets = new int[objects.size()];
    for (int index = 0; index < objects.size(); index++) {
      offsets[index] = file.size();
      file.write(ascii((index + 1) + " 0 obj\n"));
      file.write(objects.get(index));
      file.write(ascii("\nendobj\n"));
    }
    final int xrefOffset = file.size();
    file.write(ascii("xref\n0 " + (objects.size() + 1) + "\n"));
    file.write(ascii("0000000000 65535 f \n"));
    for (final int offset : offsets) {
      file.write(ascii(String.format(Locale.ROOT, "%010d 00000 n \n", offset)));
    }
    file.write(
        ascii(
            "trailer\n<< /Size " + (objects.size() + 1) + " /Root 1 0 R /Info 5 0 R >>\nstartxref\n"
                + xrefOffset + "\n%%EOF\n"));
    return file.toByteArray();
  }

  private static byte[] info(final ReportResult result) {
    final String title = result.title().replaceAll("[^\\x20-\\x7E]", "?")
        .replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    return ascii("<< /Title (" + title + ") /Producer (Laboratory quality control) >>");
  }

  private static byte[] stream(final byte[] content) throws IOException {
    final ByteArrayOutputStream out = new ByteArrayOutputStream();
    out.write(ascii("<< /Length " + content.length + " >>\nstream\n"));
    out.write(content);
    out.write(ascii("\nendstream"));
    return out.toByteArray();
  }

  private static byte[] ascii(final String text) {
    return text.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
  }
}
