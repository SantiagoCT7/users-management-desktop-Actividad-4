package com.jcaa.usersmanagement.domain.exception;

public final class InvalidSampleIdException extends DomainException {

  private static final String MESSAGE_EMPTY = "The sample id must not be empty.";

  private InvalidSampleIdException(final String message) {
    super(message);
  }

  public static InvalidSampleIdException becauseValueIsEmpty() {
    return new InvalidSampleIdException(MESSAGE_EMPTY);
  }
}
