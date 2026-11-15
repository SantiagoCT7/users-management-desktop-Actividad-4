package com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception;

public final class SamplePersistenceException extends RuntimeException {

  private static final String MESSAGE_SAVE = "Failed to save sample with ID: '%s'.";
  private static final String MESSAGE_UPDATE = "Failed to update sample with ID: '%s'.";
  private static final String MESSAGE_FIND = "Failed to find sample with ID: '%s'.";
  private static final String MESSAGE_ALL = "Failed to retrieve all samples.";
  private static final String MESSAGE_DELETE = "Failed to delete sample with ID: '%s'.";

  private SamplePersistenceException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static SamplePersistenceException becauseSaveFailed(
      final String sampleId, final Throwable cause) {
    return new SamplePersistenceException(String.format(MESSAGE_SAVE, sampleId), cause);
  }

  public static SamplePersistenceException becauseUpdateFailed(
      final String sampleId, final Throwable cause) {
    return new SamplePersistenceException(String.format(MESSAGE_UPDATE, sampleId), cause);
  }

  public static SamplePersistenceException becauseFindByIdFailed(
      final String sampleId, final Throwable cause) {
    return new SamplePersistenceException(String.format(MESSAGE_FIND, sampleId), cause);
  }

  public static SamplePersistenceException becauseFindAllFailed(final Throwable cause) {
    return new SamplePersistenceException(MESSAGE_ALL, cause);
  }

  public static SamplePersistenceException becauseDeleteFailed(
      final String sampleId, final Throwable cause) {
    return new SamplePersistenceException(String.format(MESSAGE_DELETE, sampleId), cause);
  }
}
