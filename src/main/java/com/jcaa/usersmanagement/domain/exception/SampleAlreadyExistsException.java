package com.jcaa.usersmanagement.domain.exception;

public final class SampleAlreadyExistsException extends DomainException {

  private static final String MESSAGE_ID_EXISTS = "A sample with id '%s' already exists.";

  private SampleAlreadyExistsException(final String message) {
    super(message);
  }

  public static SampleAlreadyExistsException becauseIdAlreadyExists(final String sampleId) {
    return new SampleAlreadyExistsException(String.format(MESSAGE_ID_EXISTS, sampleId));
  }
}
