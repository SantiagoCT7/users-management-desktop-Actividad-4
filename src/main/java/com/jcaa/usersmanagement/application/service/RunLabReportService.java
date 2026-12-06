package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.RunLabReportUseCase;
import com.jcaa.usersmanagement.application.port.out.LabReportQueryPort;
import com.jcaa.usersmanagement.application.service.dto.query.LabReportRequest;
import com.jcaa.usersmanagement.domain.exception.InvalidReportParameterException;
import com.jcaa.usersmanagement.domain.model.ReportParameter;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Use case: validates the filters typed by the user, converts them to their real types and
 * delegates the execution to the {@link LabReportQueryPort} (output port).
 */
public final class RunLabReportService implements RunLabReportUseCase {

  private static final int MAX_LIMIT = 100;

  private final LabReportQueryPort queryPort;

  public RunLabReportService(final LabReportQueryPort queryPort) {
    this.queryPort = Objects.requireNonNull(queryPort, "queryPort");
  }

  @Override
  public ReportResult execute(final LabReportRequest request) {
    return switch (request.type()) {
      case CUSTOMERS_BY_REGION ->
          queryPort.findCustomersByRegion(text(request, "region"));
      case CUSTOMER_TEST_HISTORY ->
          queryPort.findTestHistoryByCustomer(text(request, "customer_id"));
      case TESTS_BETWEEN_DATES -> findBetweenDates(request);
      case MOST_TESTED_PRODUCTS ->
          queryPort.findMostTestedProducts(date(request, "since"), limit(request));
      case CUSTOMERS_ABOVE_AMOUNT ->
          queryPort.findCustomersAboveAmount(amount(request, "min_amount"));
    };
  }

  private ReportResult findBetweenDates(final LabReportRequest request) {
    final LocalDate from = date(request, "from");
    final LocalDate to = date(request, "to");
    if (from.isAfter(to)) {
      throw InvalidReportParameterException.becauseValueIsInvalid(
          "from", from.toString(), "must not be after the 'to' date (" + to + ")");
    }
    return queryPort.findTestsBetweenDates(from, to);
  }

  // -- filter parsing ------------------------------------------------------------------------

  private static String text(final LabReportRequest request, final String name) {
    return resolve(request, name);
  }

  private static LocalDate date(final LabReportRequest request, final String name) {
    final String value = resolve(request, name);
    try {
      return LocalDate.parse(value);
    } catch (final DateTimeParseException exception) {
      throw InvalidReportParameterException.becauseValueIsInvalid(
          label(request, name), value, "use the format yyyy-MM-dd");
    }
  }

  private static int limit(final LabReportRequest request) {
    final String value = resolve(request, "limit");
    try {
      final int limit = Integer.parseInt(value);
      if (limit < 1 || limit > MAX_LIMIT) {
        throw new NumberFormatException("out of range");
      }
      return limit;
    } catch (final NumberFormatException exception) {
      throw InvalidReportParameterException.becauseValueIsInvalid(
          label(request, "limit"), value, "enter a whole number between 1 and " + MAX_LIMIT);
    }
  }

  private static BigDecimal amount(final LabReportRequest request, final String name) {
    final String value = resolve(request, name);
    try {
      final BigDecimal amount = new BigDecimal(value);
      if (amount.signum() < 0) {
        throw new NumberFormatException("negative");
      }
      return amount;
    } catch (final NumberFormatException exception) {
      throw InvalidReportParameterException.becauseValueIsInvalid(
          label(request, name), value, "enter a number greater than or equal to 0");
    }
  }

  /** Returns the typed value, or the default when blank; fails when a required filter is blank. */
  private static String resolve(final LabReportRequest request, final String name) {
    final ReportParameter parameter = parameterOf(request, name);
    final String raw = request.arguments().getOrDefault(name, "").trim();
    if (!raw.isEmpty()) {
      return raw;
    }
    if (parameter.required()) {
      throw InvalidReportParameterException.becauseValueIsRequired(parameter.label());
    }
    return parameter.defaultValue();
  }

  private static String label(final LabReportRequest request, final String name) {
    return parameterOf(request, name).label();
  }

  private static ReportParameter parameterOf(final LabReportRequest request, final String name) {
    return request.type().getParameters().stream()
        .filter(parameter -> parameter.name().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("Unknown filter '" + name + "'"));
  }
}
