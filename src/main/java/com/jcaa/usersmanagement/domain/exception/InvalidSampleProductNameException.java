package com.jcaa.usersmanagement.domain.exception;

public final class InvalidSampleProductNameException extends DomainException {

  private static final String MESSAGE_EMPTY = "The sample product name must not be empty.";
  private static final String MESSAGE_TOO_SHORT =
      "The sample product name must have at least %d characters.";

  private InvalidSampleProductNameException(final String message) {
    super(message);
  }

  public static InvalidSampleProductNameException becauseValueIsEmpty() {
    return new InvalidSampleProductNameException(MESSAGE_EMPTY);
  }

  public static InvalidSampleProductNameException becauseLengthIsTooShort(final int minimum) {
    return new InvalidSampleProductNameException(String.format(MESSAGE_TOO_SHORT, minimum));
  }
}
