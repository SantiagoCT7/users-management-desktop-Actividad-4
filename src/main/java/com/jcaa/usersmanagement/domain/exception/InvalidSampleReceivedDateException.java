package com.jcaa.usersmanagement.domain.exception;

public final class InvalidSampleReceivedDateException extends DomainException {

  private static final String MESSAGE_FORMAT =
      "Invalid received date: '%s'. Expected format: yyyy-MM-dd.";

  private InvalidSampleReceivedDateException(final String message) {
    super(message);
  }

  public static InvalidSampleReceivedDateException becauseFormatIsInvalid(final String value) {
    return new InvalidSampleReceivedDateException(String.format(MESSAGE_FORMAT, value));
  }
}
