package com.jcaa.usersmanagement.domain.exception;

public final class InvalidSampleBatchCodeException extends DomainException {

  private static final String MESSAGE_EMPTY = "The sample batch code must not be empty.";

  private InvalidSampleBatchCodeException(final String message) {
    super(message);
  }

  public static InvalidSampleBatchCodeException becauseValueIsEmpty() {
    return new InvalidSampleBatchCodeException(MESSAGE_EMPTY);
  }
}
