package com.jcaa.usersmanagement.domain.valueobject;

import com.jcaa.usersmanagement.domain.exception.InvalidSampleBatchCodeException;
import java.util.Objects;

public record SampleBatchCode(String value) {

  public SampleBatchCode {
    final String normalizedValue =
        Objects.requireNonNull(value, "SampleBatchCode cannot be null").trim();
    validateNotEmpty(normalizedValue);
    value = normalizedValue;
  }

  private static void validateNotEmpty(final String normalizedValue) {
    if (normalizedValue.isEmpty()) {
      throw InvalidSampleBatchCodeException.becauseValueIsEmpty();
    }
  }

  @Override
  public String toString() {
    return value;
  }
}
