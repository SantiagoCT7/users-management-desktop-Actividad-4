package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Strategy: exports a {@link ReportResult} as an Excel workbook (.xlsx, Office Open XML).
 *
 * <p>The workbook is written directly with {@link ZipOutputStream}, so no extra library is needed.
 * Sheet "Result" holds the table (bold header, frozen first row, numbers stored as numbers) and
 * sheet "Info" holds the query name, date, record count and filters.
 */
public final class ExcelReportExporter extends AbstractFileReportExporter {

  private static final int STYLE_HEADER = 1;
  private static final int STYLE_DECIMAL = 2;
  private static final int MAX_COLUMN_CHARS = 45;

  @Override
  public ExportFormat format() {
    return ExportFormat.EXCEL;
  }

  @Override
  protected byte[] render(final ReportResult result) throws IOException {
    final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    try (ZipOutputStream zip = new ZipOutputStream(buffer, StandardCharsets.UTF_8)) {
      put(zip, "[Content_Types].xml", CONTENT_TYPES);
      put(zip, "_rels/.rels", ROOT_RELS);
      put(zip, "xl/workbook.xml", WORKBOOK);
      put(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS);
      put(zip, "xl/styles.xml", STYLES);
      put(zip, "xl/worksheets/sheet1.xml", resultSheet(result));
      put(zip, "xl/worksheets/sheet2.xml", infoSheet(result));
    }
    return buffer.toByteArray();
  }

  // -- sheets ----------------------------------------------------------------------------------

  private static String resultSheet(final ReportResult result) {
    final StringBuilder xml = new StringBuilder(2048);
    xml.append(XML_HEADER)
        .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
    xml.append("<sheetViews><sheetView workbookViewId=\"0\">")
        .append("<pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/>")
        .append("</sheetView></sheetViews>");
    appendColumnWidths(xml, result);
    xml.append("<sheetData>");

    xml.append("<row r=\"1\">");
    for (int column = 0; column < result.columns().size(); column++) {
      appendString(xml, cellRef(column, 1), result.columns().get(column), STYLE_HEADER);
    }
    xml.append("</row>");

    int rowNumber = 2;
    for (final List<Object> row : result.rows()) {
      xml.append("<row r=\"").append(rowNumber).append("\">");
      for (int column = 0; column < row.size(); column++) {
        appendValue(xml, cellRef(column, rowNumber), row.get(column));
      }
      xml.append("</row>");
      rowNumber++;
    }
    xml.append("</sheetData></worksheet>");
    return xml.toString();
  }

  private static String infoSheet(final ReportResult result) {
    final StringBuilder xml = new StringBuilder(1024);
    xml.append(XML_HEADER)
        .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
        .append("<cols><col min=\"1\" max=\"1\" width=\"22\" customWidth=\"1\"/>")
        .append("<col min=\"2\" max=\"2\" width=\"60\" customWidth=\"1\"/></cols><sheetData>");
    int rowNumber = 1;
    rowNumber = infoRow(xml, rowNumber, "Query", result.title());
    rowNumber = infoRow(xml, rowNumber, "Code", result.code());
    rowNumber = infoRow(xml, rowNumber, "Generated at", ReportValueFormatter.text(result.generatedAt()));
    rowNumber = infoRow(xml, rowNumber, "Records", String.valueOf(result.recordCount()));
    for (final Map.Entry<String, String> entry : result.parameters().entrySet()) {
      rowNumber = infoRow(xml, rowNumber, "Filter: " + entry.getKey(), entry.getValue());
    }
    xml.append("</sheetData></worksheet>");
    return xml.toString();
  }

  private static int infoRow(
      final StringBuilder xml, final int rowNumber, final String label, final String value) {
    xml.append("<row r=\"").append(rowNumber).append("\">");
    appendString(xml, "A" + rowNumber, label, STYLE_HEADER);
    appendString(xml, "B" + rowNumber, value, 0);
    xml.append("</row>");
    return rowNumber + 1;
  }

  private static void appendColumnWidths(final StringBuilder xml, final ReportResult result) {
    xml.append("<cols>");
    for (int column = 0; column < result.columns().size(); column++) {
      int width = result.columns().get(column).length();
      for (final List<Object> row : result.rows()) {
        width = Math.max(width, ReportValueFormatter.text(row.get(column)).length());
      }
      xml.append("<col min=\"")
          .append(column + 1)
          .append("\" max=\"")
          .append(column + 1)
          .append("\" width=\"")
          .append(Math.min(width + 3, MAX_COLUMN_CHARS))
          .append("\" customWidth=\"1\"/>");
    }
    xml.append("</cols>");
  }

  // -- cells -----------------------------------------------------------------------------------

  private static void appendValue(final StringBuilder xml, final String ref, final Object value) {
    if (value == null) {
      return; // empty cell
    }
    if (value instanceof BigDecimal decimal) {
      appendNumber(xml, ref, decimal.toPlainString(), STYLE_DECIMAL);
    } else if (value instanceof Number number) {
      appendNumber(xml, ref, String.valueOf(number), 0);
    } else {
      appendString(xml, ref, ReportValueFormatter.text(value), 0);
    }
  }

  private static void appendNumber(
      final StringBuilder xml, final String ref, final String number, final int style) {
    xml.append("<c r=\"").append(ref).append("\" s=\"").append(style).append("\"><v>")
        .append(number)
        .append("</v></c>");
  }

  private static void appendString(
      final StringBuilder xml, final String ref, final String text, final int style) {
    xml.append("<c r=\"").append(ref).append("\" s=\"").append(style).append("\" t=\"inlineStr\">")
        .append("<is><t xml:space=\"preserve\">")
        .append(escape(text))
        .append("</t></is></c>");
  }

  /** Column letters (A, B, ... Z, AA, ...) followed by the 1-based row number. */
  static String cellRef(final int columnIndex, final int rowNumber) {
    final StringBuilder letters = new StringBuilder();
    int remaining = columnIndex;
    do {
      letters.insert(0, (char) ('A' + remaining % 26));
      remaining = remaining / 26 - 1;
    } while (remaining >= 0);
    return letters.toString() + rowNumber;
  }

  /** Escapes XML special characters and drops characters that are illegal in XML 1.0. */
  static String escape(final String text) {
    final StringBuilder escaped = new StringBuilder(text.length());
    for (int index = 0; index < text.length(); index++) {
      final char character = text.charAt(index);
      switch (character) {
        case '&' -> escaped.append("&amp;");
        case '<' -> escaped.append("&lt;");
        case '>' -> escaped.append("&gt;");
        case '"' -> escaped.append("&quot;");
        default -> {
          final boolean legal =
              character == '\t' || character == '\n' || character == '\r' || character >= 0x20;
          if (legal) {
            escaped.append(character);
          }
        }
      }
    }
    return escaped.toString();
  }

  private static void put(final ZipOutputStream zip, final String name, final String content)
      throws IOException {
    zip.putNextEntry(new ZipEntry(name));
    zip.write(content.getBytes(StandardCharsets.UTF_8));
    zip.closeEntry();
  }

  // -- static parts of the package -------------------------------------------------------------

  private static final String XML_HEADER =
      "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>";

  private static final String CONTENT_TYPES =
      XML_HEADER
          + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
          + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
          + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
          + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
          + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
          + "<Override PartName=\"/xl/worksheets/sheet2.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
          + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
          + "</Types>";

  private static final String ROOT_RELS =
      XML_HEADER
          + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
          + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
          + "</Relationships>";

  private static final String WORKBOOK =
      XML_HEADER
          + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
          + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
          + "<sheets><sheet name=\"Result\" sheetId=\"1\" r:id=\"rId1\"/>"
          + "<sheet name=\"Info\" sheetId=\"2\" r:id=\"rId2\"/></sheets></workbook>";

  private static final String WORKBOOK_RELS =
      XML_HEADER
          + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
          + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
          + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet2.xml\"/>"
          + "<Relationship Id=\"rId3\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
          + "</Relationships>";

  /** Style 0 = default, 1 = bold header with grey fill, 2 = number with two decimals. */
  private static final String STYLES =
      XML_HEADER
          + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
          + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
          + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts>"
          + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill>"
          + "<fill><patternFill patternType=\"gray125\"/></fill>"
          + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFD9E2F3\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>"
          + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
          + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
          + "<cellXfs count=\"3\">"
          + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
          + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/>"
          + "<xf numFmtId=\"4\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"
          + "</cellXfs>"
          + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
          + "</styleSheet>";
}
