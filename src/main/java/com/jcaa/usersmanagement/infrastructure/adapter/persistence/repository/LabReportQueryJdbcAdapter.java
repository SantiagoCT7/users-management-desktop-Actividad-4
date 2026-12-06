package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.LabReportQueryPort;
import com.jcaa.usersmanagement.domain.enums.LabReportType;
import com.jcaa.usersmanagement.domain.exception.ReportQueryException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper.ReportResultSetMapper;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Output adapter of the CEA queries: plain SQL over JDBC (no ORM) against the remote relational
 * database. Every execution opens its own connection (try-with-resources), so an unreachable
 * database only fails that query and the console goes back to the menu.
 *
 * <p>Every value typed by the user is bound with {@link PreparedStatement} placeholders ({@code
 * ?}); no SQL text is built by concatenating user input.
 */
public final class LabReportQueryJdbcAdapter implements LabReportQueryPort {

  /** Q1 - Registered customers (filter: region). */
  static final String SQL_CUSTOMERS_BY_REGION =
      "SELECT c.id AS customer_id, c.name AS customer_name, c.contact_email, c.phone, "
          + "c.city, c.region, c.registered_at "
          + "FROM customers c "
          + "WHERE (? = '' OR c.region = ?) "
          + "ORDER BY c.name ASC";

  /** Q2 - Test history of one customer (join of 5 tables, filter: customer id). */
  static final String SQL_TEST_HISTORY_BY_CUSTOMER =
      "SELECT t.performed_at, s.id AS sample_id, s.product_name, s.batch_code, "
          + "tt.name AS test_type, t.result, t.fee "
          + "FROM customers c "
          + "JOIN batches b ON b.customer_id = c.id "
          + "JOIN samples s ON s.batch_code = b.batch_code "
          + "JOIN tests t ON t.sample_id = s.id "
          + "JOIN test_types tt ON tt.id = t.test_type_id "
          + "WHERE c.id = ? "
          + "ORDER BY t.performed_at DESC, t.id DESC";

  /** Q3 - Tests performed in a period (join of 4 tables, filter: date range). */
  static final String SQL_TESTS_BETWEEN_DATES =
      "SELECT t.id AS test_id, t.performed_at, s.id AS sample_id, s.product_name, "
          + "tt.name AS test_type, u.name AS analyst, t.result, t.fee "
          + "FROM tests t "
          + "JOIN samples s ON s.id = t.sample_id "
          + "JOIN test_types tt ON tt.id = t.test_type_id "
          + "JOIN users u ON u.id = t.analyst_id "
          + "WHERE t.performed_at BETWEEN ? AND ? "
          + "ORDER BY t.performed_at ASC, t.id ASC";

  /** Q4 - Most tested products (aggregation: COUNT, SUM; filters: since date and limit). */
  static final String SQL_MOST_TESTED_PRODUCTS =
      "SELECT s.product_name, "
          + "COUNT(DISTINCT s.id) AS samples, "
          + "COUNT(t.id) AS total_tests, "
          + "SUM(CASE WHEN t.result = 'PASSED' THEN 1 ELSE 0 END) AS passed_tests, "
          + "SUM(t.fee) AS billed_amount "
          + "FROM samples s "
          + "JOIN tests t ON t.sample_id = s.id "
          + "WHERE t.performed_at >= ? "
          + "GROUP BY s.product_name "
          + "ORDER BY total_tests DESC, billed_amount DESC, s.product_name ASC "
          + "LIMIT ?";

  /** Q5 - Customers billed above an amount (join + GROUP BY + HAVING with a parameter). */
  static final String SQL_CUSTOMERS_ABOVE_AMOUNT =
      "SELECT c.id AS customer_id, c.name AS customer_name, c.city, "
          + "COUNT(t.id) AS total_tests, SUM(t.fee) AS billed_amount "
          + "FROM customers c "
          + "JOIN batches b ON b.customer_id = c.id "
          + "JOIN samples s ON s.batch_code = b.batch_code "
          + "JOIN tests t ON t.sample_id = s.id "
          + "GROUP BY c.id, c.name, c.city "
          + "HAVING SUM(t.fee) > ? "
          + "ORDER BY billed_amount DESC, c.id ASC";

  private final Supplier<Connection> connectionSupplier;

  public LabReportQueryJdbcAdapter(final DatabaseConfig config) {
    this(() -> DatabaseConnectionFactory.createConnection(config));
  }

  /** Visible for tests: lets a test inject a mock connection. */
  LabReportQueryJdbcAdapter(final Supplier<Connection> connectionSupplier) {
    this.connectionSupplier = Objects.requireNonNull(connectionSupplier, "connectionSupplier");
  }

  @Override
  public ReportResult findCustomersByRegion(final String region) {
    final String value = region == null ? "" : region.trim();
    return execute(
        LabReportType.CUSTOMERS_BY_REGION,
        Map.of("region", value.isEmpty() ? "(all)" : value),
        SQL_CUSTOMERS_BY_REGION,
        statement -> {
          statement.setString(1, value);
          statement.setString(2, value);
        });
  }

  @Override
  public ReportResult findTestHistoryByCustomer(final String customerId) {
    return execute(
        LabReportType.CUSTOMER_TEST_HISTORY,
        Map.of("customer_id", customerId),
        SQL_TEST_HISTORY_BY_CUSTOMER,
        statement -> statement.setString(1, customerId));
  }

  @Override
  public ReportResult findTestsBetweenDates(final LocalDate from, final LocalDate to) {
    final Map<String, String> parameters = new LinkedHashMap<>();
    parameters.put("from", from.toString());
    parameters.put("to", to.toString());
    return execute(
        LabReportType.TESTS_BETWEEN_DATES,
        parameters,
        SQL_TESTS_BETWEEN_DATES,
        statement -> {
          statement.setDate(1, Date.valueOf(from));
          statement.setDate(2, Date.valueOf(to));
        });
  }

  @Override
  public ReportResult findMostTestedProducts(final LocalDate since, final int limit) {
    final Map<String, String> parameters = new LinkedHashMap<>();
    parameters.put("since", since.toString());
    parameters.put("limit", String.valueOf(limit));
    return execute(
        LabReportType.MOST_TESTED_PRODUCTS,
        parameters,
        SQL_MOST_TESTED_PRODUCTS,
        statement -> {
          statement.setDate(1, Date.valueOf(since));
          statement.setInt(2, limit);
        });
  }

  @Override
  public ReportResult findCustomersAboveAmount(final BigDecimal minimumAmount) {
    return execute(
        LabReportType.CUSTOMERS_ABOVE_AMOUNT,
        Map.of("min_amount", minimumAmount.toPlainString()),
        SQL_CUSTOMERS_ABOVE_AMOUNT,
        statement -> statement.setBigDecimal(1, minimumAmount));
  }

  // -- shared execution ------------------------------------------------------------------------

  private ReportResult execute(
      final LabReportType type,
      final Map<String, String> parameters,
      final String sql,
      final StatementBinder binder) {
    try (final Connection connection = connectionSupplier.get();
        final PreparedStatement statement = connection.prepareStatement(sql)) {
      binder.bind(statement);
      try (final ResultSet resultSet = statement.executeQuery()) {
        return ReportResultSetMapper.toReportResult(
            type.getCode(), type.getTitle(), parameters, resultSet);
      }
    } catch (final PersistenceException exception) {
      // The connection could not be opened (host down, wrong credentials, TLS problem...)
      throw ReportQueryException.becauseDatabaseUnavailable(exception);
    } catch (final SQLException exception) {
      throw ReportQueryException.becauseQueryFailed(type.getCode(), exception);
    }
  }

  @FunctionalInterface
  private interface StatementBinder {
    void bind(PreparedStatement statement) throws SQLException;
  }
}
