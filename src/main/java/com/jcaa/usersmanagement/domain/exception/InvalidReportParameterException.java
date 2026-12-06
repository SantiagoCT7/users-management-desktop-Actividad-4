package com.jcaa.usersmanagement.domain.exception;

public final class InvalidReportParameterException extends DomainException {

  private static final String MESSAGE_REQUIRED = "The filter '%s' is required.";
  private static final String MESSAGE_INVALID = "The filter '%s' has an invalid value '%s': %s";

  private InvalidReportParameterException(final String message) {
    super(message);
  }

  public static InvalidReportParameterException becauseValueIsRequired(final String label) {
    return new InvalidReportParameterException(String.format(MESSAGE_REQUIRED, label));
  }

  public static InvalidReportParameterException becauseValueIsInvalid(
      final String label, final String value, final String expectation) {
    return new InvalidReportParameterException(
        String.format(MESSAGE_INVALID, label, value, expectation));
  }
}
