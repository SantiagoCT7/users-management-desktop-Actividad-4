package com.jcaa.usersmanagement.domain.exception;

public final class ReportQueryException extends DomainException {

  private static final String MESSAGE_UNAVAILABLE =
      "The remote database is not reachable right now. Detail: %s";
  private static final String MESSAGE_QUERY_FAILED = "The query '%s' could not be executed. Detail: %s";

  private ReportQueryException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ReportQueryException becauseDatabaseUnavailable(final Throwable cause) {
    return new ReportQueryException(String.format(MESSAGE_UNAVAILABLE, rootMessage(cause)), cause);
  }

  public static ReportQueryException becauseQueryFailed(
      final String reportCode, final Throwable cause) {
    return new ReportQueryException(
        String.format(MESSAGE_QUERY_FAILED, reportCode, rootMessage(cause)), cause);
  }

  private static String rootMessage(final Throwable cause) {
    Throwable current = cause;
    while (current.getCause() != null && current.getCause() != current) {
      current = current.getCause();
    }
    final String message = current.getMessage();
    return message == null || message.isBlank() ? current.getClass().getSimpleName() : message;
  }
}
