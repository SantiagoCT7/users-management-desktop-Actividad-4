package com.jcaa.usersmanagement.domain.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.jcaa.usersmanagement.domain.exception.InvalidSampleStatusException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SampleStatus")
class SampleStatusTest {

  @Test
  @DisplayName("fromString() ignora mayúsculas y minúsculas")
  void shouldParseIgnoringCase() {
    assertEquals(SampleStatus.IN_ANALYSIS, SampleStatus.fromString("in_analysis"));
    assertEquals(SampleStatus.RECEIVED, SampleStatus.fromString("RECEIVED"));
  }

  @Test
  @DisplayName("fromString() lanza InvalidSampleStatusException con valor desconocido")
  void shouldThrowWhenValueIsUnknown() {
    assertThrows(InvalidSampleStatusException.class, () -> SampleStatus.fromString("UNKNOWN"));
  }
}
