package com.jcaa.usersmanagement.domain.exception;

public final class InvalidSampleStatusException extends DomainException {

  private static final String MESSAGE_INVALID =
      "Invalid sample status: '%s'. Allowed: RECEIVED, IN_ANALYSIS, ANALYZED, DISCARDED.";

  private InvalidSampleStatusException(final String message) {
    super(message);
  }

  public static InvalidSampleStatusException becauseValueIsInvalid(final String value) {
    return new InvalidSampleStatusException(String.format(MESSAGE_INVALID, value));
  }
}
