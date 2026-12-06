package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MenuOption {

  LIST_USERS(1, "List all users"),
  FIND_USER(2, "Find user by ID"),
  CREATE_USER(3, "Create user"),
  UPDATE_USER(4, "Update user"),
  DELETE_USER(5, "Delete user"),
  LOGIN(6, "Login"),
  LIST_SAMPLES(7, "List all samples"),
  FIND_SAMPLE(8, "Find sample by ID"),
  CREATE_SAMPLE(9, "Create sample"),
  UPDATE_SAMPLE(10, "Update sample"),
  DELETE_SAMPLE(11, "Delete sample"),
  REPORT_CUSTOMERS(12, "Report 1 - Registered customers (filter: region)"),
  REPORT_CUSTOMER_HISTORY(13, "Report 2 - Test history of a customer (filter: customer ID)"),
  REPORT_TESTS_PERIOD(14, "Report 3 - Tests performed in a period (filter: dates)"),
  REPORT_TOP_PRODUCTS(15, "Report 4 - Most tested products (aggregation)"),
  REPORT_CUSTOMERS_AMOUNT(16, "Report 5 - Customers billed above an amount (aggregation)"),
  EXPORT_REPORT(17, "Export last report (JSON / Excel / PDF)"),
  NOTIFY_REPORT(18, "Send e-mail notification of the last export"),
  EXIT(0, "Exit");

  private final int number;
  private final String description;

  public static Optional<MenuOption> fromNumber(final int number) {
    for (final MenuOption option : values()) {
      if (option.number == number) {
        return Optional.of(option);
      }
    }
    return Optional.empty();
  }
}

