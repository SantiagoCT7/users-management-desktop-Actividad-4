package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.NotifyReportUseCase;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;

/**
 * Sends the "report generated" notification through {@link EmailSenderPort}. The e-mail carries
 * only the query name, date, format and record count (no credentials, no data rows).
 */
public final class ReportNotificationService implements NotifyReportUseCase {

  private static final String TEMPLATE_PATH = "/templates/report-generated.html";
  private static final String SUBJECT = "Reporte generado: %s (%s)";
  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final EmailSenderPort emailSenderPort;

  public ReportNotificationService(final EmailSenderPort emailSenderPort) {
    this.emailSenderPort = Objects.requireNonNull(emailSenderPort, "emailSenderPort");
  }

  @Override
  public NotificationOutcome execute(
      final ExportedReport report, final String destinationEmail, final String destinationName) {
    try {
      final String body = render(loadTemplate(), valuesOf(report));
      final String subject =
          String.format(SUBJECT, report.reportTitle(), report.format().getLabel());
      emailSenderPort.send(
          new EmailDestinationModel(destinationEmail, destinationName, subject, body));
      return NotificationOutcome.sentTo(destinationEmail);
    } catch (final RuntimeException exception) {
      // Any failure (SMTP down, wrong credentials, blank destination, missing template) is
      // reported to the caller; the exported file is not touched.
      return NotificationOutcome.failed(destinationEmail, exception.getMessage());
    }
  }

  private static Map<String, String> valuesOf(final ExportedReport report) {
    return Map.of(
        "report", escape(report.reportTitle()),
        "code", escape(report.reportCode()),
        "date", report.generatedAt().format(DATE_FORMAT),
        "format", escape(report.format().getLabel()),
        "records", String.valueOf(report.recordCount()),
        "file", escape(report.file().getFileName().toString()));
  }

  private static String render(final String template, final Map<String, String> values) {
    String result = template;
    for (final Map.Entry<String, String> entry : values.entrySet()) {
      result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
    }
    return result;
  }

  private String loadTemplate() {
    try (InputStream stream = getClass().getResourceAsStream(TEMPLATE_PATH)) {
      if (stream == null) {
        throw new IllegalStateException("Template not found: " + TEMPLATE_PATH);
      }
      return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (final IOException exception) {
      throw new IllegalStateException("Template could not be read: " + TEMPLATE_PATH, exception);
    }
  }

  private static String escape(final String value) {
    return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }
}
