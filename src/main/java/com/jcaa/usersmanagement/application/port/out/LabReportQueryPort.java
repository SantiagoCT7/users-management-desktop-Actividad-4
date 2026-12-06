package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Output port for the CEA queries. The application layer only knows this contract; the JDBC
 * adapter decides how the SQL is executed against the (remote) relational database.
 */
public interface LabReportQueryPort {

  /** Q1 - customers, optionally filtered by region ({@code ""} returns all of them). */
  ReportResult findCustomersByRegion(String region);

  /** Q2 - tests performed on the samples of every batch that belongs to one customer. */
  ReportResult findTestHistoryByCustomer(String customerId);

  /** Q3 - tests performed between two dates (inclusive) with sample, type and analyst. */
  ReportResult findTestsBetweenDates(LocalDate from, LocalDate to);

  /** Q4 - products ranked by number of tests, with billed amount (aggregation). */
  ReportResult findMostTestedProducts(LocalDate since, int limit);

  /** Q5 - customers whose total billed amount for tests is greater than the given value. */
  ReportResult findCustomersAboveAmount(BigDecimal minimumAmount);
}
