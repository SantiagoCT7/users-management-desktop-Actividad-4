package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.jcaa.usersmanagement.application.port.out.LabReportQueryPort;
import com.jcaa.usersmanagement.application.service.dto.query.LabReportRequest;
import com.jcaa.usersmanagement.domain.enums.LabReportType;
import com.jcaa.usersmanagement.domain.exception.InvalidReportParameterException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for RunLabReportService using a hand-written fake of the output port. */
@DisplayName("RunLabReportService")
class RunLabReportServiceTest {

  /** Records the arguments received so tests can assert the parsed filters. */
  private static final class FakePort implements LabReportQueryPort {
    String lastCall = "";

    private ReportResult result(final String code) {
      return new ReportResult(code, code, Map.of(), List.of(), List.of(), LocalDateTime.now());
    }

    @Override
    public ReportResult findCustomersByRegion(final String region) {
      lastCall = "region=" + region;
      return result("Q1");
    }

    @Override
    public ReportResult findTestHistoryByCustomer(final String customerId) {
      lastCall = "customer=" + customerId;
      return result("Q2");
    }

    @Override
    public ReportResult findTestsBetweenDates(final LocalDate from, final LocalDate to) {
      lastCall = "from=" + from + ",to=" + to;
      return result("Q3");
    }

    @Override
    public ReportResult findMostTestedProducts(final LocalDate since, final int limit) {
      lastCall = "since=" + since + ",limit=" + limit;
      return result("Q4");
    }

    @Override
    public ReportResult findCustomersAboveAmount(final BigDecimal minimumAmount) {
      lastCall = "min=" + minimumAmount;
      return result("Q5");
    }
  }

  private final FakePort port = new FakePort();
  private final RunLabReportService service = new RunLabReportService(port);

  @Test
  @DisplayName("optional region defaults to blank (all customers)")
  void shouldUseBlankRegionByDefault() {
    service.execute(new LabReportRequest(LabReportType.CUSTOMERS_BY_REGION, Map.of()));
    assertEquals("region=", port.lastCall);
  }

  @Test
  @DisplayName("customer id is required")
  void shouldRequireCustomerId() {
    final LabReportRequest request =
        new LabReportRequest(LabReportType.CUSTOMER_TEST_HISTORY, Map.of("customer_id", "  "));
    assertThrows(InvalidReportParameterException.class, () -> service.execute(request));
  }

  @Test
  @DisplayName("dates are parsed and an inverted range is rejected")
  void shouldParseDatesAndRejectInvertedRange() {
    service.execute(
        new LabReportRequest(
            LabReportType.TESTS_BETWEEN_DATES, Map.of("from", "2026-11-01", "to", "2026-11-30")));
    assertEquals("from=2026-11-01,to=2026-11-30", port.lastCall);

    final LabReportRequest inverted =
        new LabReportRequest(
            LabReportType.TESTS_BETWEEN_DATES, Map.of("from", "2026-12-01", "to", "2026-11-30"));
    assertThrows(InvalidReportParameterException.class, () -> service.execute(inverted));
  }

  @Test
  @DisplayName("invalid date text is rejected")
  void shouldRejectInvalidDate() {
    final LabReportRequest request =
        new LabReportRequest(
            LabReportType.TESTS_BETWEEN_DATES, Map.of("from", "01/11/2026", "to", "2026-11-30"));
    assertThrows(InvalidReportParameterException.class, () -> service.execute(request));
  }

  @Test
  @DisplayName("top products uses the defaults when the filters are blank")
  void shouldApplyDefaultsToTopProducts() {
    service.execute(new LabReportRequest(LabReportType.MOST_TESTED_PRODUCTS, Map.of()));
    assertEquals("since=2026-01-01,limit=5", port.lastCall);
  }

  @Test
  @DisplayName("limit must be a whole number between 1 and 100")
  void shouldRejectInvalidLimit() {
    for (final String limit : List.of("0", "101", "abc")) {
      final LabReportRequest request =
          new LabReportRequest(LabReportType.MOST_TESTED_PRODUCTS, Map.of("limit", limit));
      assertThrows(InvalidReportParameterException.class, () -> service.execute(request));
    }
  }

  @Test
  @DisplayName("minimum amount must be a non-negative number")
  void shouldValidateAmount() {
    service.execute(
        new LabReportRequest(LabReportType.CUSTOMERS_ABOVE_AMOUNT, Map.of("min_amount", "250000")));
    assertEquals("min=250000", port.lastCall);

    for (final String amount : List.of("-1", "abc")) {
      final LabReportRequest request =
          new LabReportRequest(LabReportType.CUSTOMERS_ABOVE_AMOUNT, Map.of("min_amount", amount));
      assertThrows(InvalidReportParameterException.class, () -> service.execute(request));
    }
  }
}
