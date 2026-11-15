package com.jcaa.usersmanagement.domain.exception;

public final class SampleNotFoundException extends DomainException {

  private static final String MESSAGE_BY_ID = "The sample with id '%s' was not found.";

  private SampleNotFoundException(final String message) {
    super(message);
  }

  public static SampleNotFoundException becauseIdWasNotFound(final String sampleId) {
    return new SampleNotFoundException(String.format(MESSAGE_BY_ID, sampleId));
  }
}
