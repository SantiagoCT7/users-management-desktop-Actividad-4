package com.jcaa.usersmanagement.application.service.dto.result;

/**
 * Result of the e-mail notification, reported separately from the export result so a mail failure
 * never hides (or deletes) the generated file.
 */
public record NotificationOutcome(boolean sent, String destination, String detail) {

  public static NotificationOutcome sentTo(final String destination) {
    return new NotificationOutcome(true, destination, "Notification delivered to the SMTP provider.");
  }

  public static NotificationOutcome failed(final String destination, final String detail) {
    return new NotificationOutcome(false, destination, detail);
  }
}
