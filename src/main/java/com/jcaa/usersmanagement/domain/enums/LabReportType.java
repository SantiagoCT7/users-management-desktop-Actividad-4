package com.jcaa.usersmanagement.domain.enums;

import com.jcaa.usersmanagement.domain.model.ReportParameter;
import com.jcaa.usersmanagement.domain.model.ReportParameter.Type;
import java.util.List;

/**
 * Catalogue of the CEA queries implemented in Activity 4 (laboratory quality control).
 *
 * <p>Each entry keeps the original statement of the CEA list so the README, the menu and the
 * exported files can be traced back to the assignment.
 */
public enum LabReportType {
  CUSTOMERS_BY_REGION(
      1,
      "Q1-customers",
      "Registered customers",
      "#1 Lista de todos los clientes registrados en el sistema",
      List.of(
          ReportParameter.optional(
              "region", "Region (Caribe, Andina, Pacifico; blank = all)", Type.TEXT, ""))),

  CUSTOMER_TEST_HISTORY(
      2,
      "Q2-customer-history",
      "Test history of a customer",
      "#9 Historial de compras de un cliente especifico",
      List.of(ReportParameter.required("customer_id", "Customer ID (e.g. CLI-001)", Type.TEXT))),

  TESTS_BETWEEN_DATES(
      3,
      "Q3-tests-period",
      "Tests performed in a period",
      "#23 Detalles de las compras realizadas durante un periodo de tiempo especifico",
      List.of(
          ReportParameter.required("from", "From date (yyyy-MM-dd)", Type.DATE),
          ReportParameter.required("to", "To date (yyyy-MM-dd)", Type.DATE))),

  MOST_TESTED_PRODUCTS(
      4,
      "Q4-top-products",
      "Most tested products",
      "#8 Detalles de los productos mas vendidos",
      List.of(
          ReportParameter.optional(
              "since", "Tests performed since (yyyy-MM-dd)", Type.DATE, "2026-01-01"),
          ReportParameter.optional("limit", "Maximum number of products", Type.INTEGER, "5"))),

  CUSTOMERS_ABOVE_AMOUNT(
      5,
      "Q5-customers-amount",
      "Customers billed above an amount",
      "#16 Lista de clientes con compras superiores a cierto monto",
      List.of(ReportParameter.required("min_amount", "Minimum billed amount (COP)", Type.DECIMAL)));

  private final int number;
  private final String code;
  private final String title;
  private final String originalStatement;
  private final List<ReportParameter> parameters;

  LabReportType(
      final int number,
      final String code,
      final String title,
      final String originalStatement,
      final List<ReportParameter> parameters) {
    this.number = number;
    this.code = code;
    this.title = title;
    this.originalStatement = originalStatement;
    this.parameters = List.copyOf(parameters);
  }

  public int getNumber() {
    return number;
  }

  public String getCode() {
    return code;
  }

  public String getTitle() {
    return title;
  }

  public String getOriginalStatement() {
    return originalStatement;
  }

  public List<ReportParameter> getParameters() {
    return parameters;
  }
}
