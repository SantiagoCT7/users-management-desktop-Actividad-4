package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Strategy exporters: each one receives the same {@link ReportResult} and must
 * produce a file with the expected extension and content.
 */
@DisplayName("Report exporters (Strategy)")
class ReportExportersTest {

  private static ReportResult sampleResult() {
    return new ReportResult(
        "Q9-test",
        "Test report",
        Map.of("customer_id", "CLI-001"),
        List.of("sample_id", "product", "fee"),
        List.of(
            Arrays.asList("MUE-001", "Leche \"UHT\"", new BigDecimal("120000.00")),
            Arrays.asList("MUE-002", null, new BigDecimal("35000.50"))),
        LocalDateTime.of(2026, 12, 5, 17, 30, 0));
  }

  private static Path tempDir() throws IOException {
    return Files.createTempDirectory("report-exporters-test");
  }

  @Test
  @DisplayName("each exporter declares its own format")
  void shouldDeclareDistinctFormats() {
    assertEquals(ExportFormat.JSON, new JsonReportExporter().format());
    assertEquals(ExportFormat.EXCEL, new ExcelReportExporter().format());
    assertEquals(ExportFormat.PDF, new PdfReportExporter().format());
  }

  @Test
  @DisplayName("JSON exporter writes escaped values, numbers as numbers and nulls")
  void shouldExportJson() throws IOException {
    final Path file = new JsonReportExporter().export(sampleResult(), tempDir());

    final String json = Files.readString(file, StandardCharsets.UTF_8);
    assertEquals("Q9-test_20261205_173000.json", file.getFileName().toString());
    assertTrue(json.contains("\"recordCount\": 2"));
    assertTrue(json.contains("\"product\": \"Leche \\\"UHT\\\"\""));
    assertTrue(json.contains("\"fee\": 120000.00"));
    assertTrue(json.contains("\"product\": null"));
  }

  @Test
  @DisplayName("Excel exporter writes a valid xlsx package with both sheets")
  void shouldExportExcel() throws IOException {
    final Path file = new ExcelReportExporter().export(sampleResult(), tempDir());

    assertEquals("Q9-test_20261205_173000.xlsx", file.getFileName().toString());
    try (ZipFile zip = new ZipFile(file.toFile())) {
      final ZipEntry sheet = zip.getEntry("xl/worksheets/sheet1.xml");
      assertTrue(sheet != null, "sheet1.xml must exist");
      final String xml =
          new String(zip.getInputStream(sheet).readAllBytes(), StandardCharsets.UTF_8);
      assertTrue(xml.contains("MUE-001"));
      assertTrue(xml.contains("<v>120000.00</v>"));
      assertTrue(zip.getEntry("xl/worksheets/sheet2.xml") != null, "Info sheet must exist");
    }
  }

  @Test
  @DisplayName("PDF exporter writes a PDF document that contains the data")
  void shouldExportPdf() throws IOException {
    final Path file = new PdfReportExporter().export(sampleResult(), tempDir());

    final byte[] bytes = Files.readAllBytes(file);
    final String text = new String(bytes, StandardCharsets.ISO_8859_1);
    assertEquals("Q9-test_20261205_173000.pdf", file.getFileName().toString());
    assertTrue(text.startsWith("%PDF-1.4"));
    assertTrue(text.contains("MUE-001"));
    assertTrue(text.trim().endsWith("%%EOF"));
  }

  @Test
  @DisplayName("cellRef converts column indexes to spreadsheet letters")
  void shouldConvertColumnIndexesToLetters() {
    assertEquals("A1", ExcelReportExporter.cellRef(0, 1));
    assertEquals("Z5", ExcelReportExporter.cellRef(25, 5));
    assertEquals("AA2", ExcelReportExporter.cellRef(26, 2));
  }

  @Test
  @DisplayName("every exporter creates the output folder when it does not exist")
  void shouldCreateOutputDirectory() throws IOException {
    final Path nested = tempDir().resolve("nested").resolve("exports");
    for (final ReportExporter exporter :
        List.of(new JsonReportExporter(), new ExcelReportExporter(), new PdfReportExporter())) {
      assertTrue(Files.exists(exporter.export(sampleResult(), nested)));
    }
    try (java.util.stream.Stream<Path> files = Files.list(nested)) {
      assertEquals(3, files.count());
    }
  }
}
