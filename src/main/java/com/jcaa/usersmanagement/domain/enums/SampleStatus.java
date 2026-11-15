package com.jcaa.usersmanagement.domain.enums;

import com.jcaa.usersmanagement.domain.exception.InvalidSampleStatusException;

public enum SampleStatus {
  RECEIVED,
  IN_ANALYSIS,
  ANALYZED,
  DISCARDED;

  public static SampleStatus fromString(final String value) {
    for (final SampleStatus status : values()) {
      if (status.name().equalsIgnoreCase(value)) {
        return status;
      }
    }
    throw InvalidSampleStatusException.becauseValueIsInvalid(value);
  }
}
