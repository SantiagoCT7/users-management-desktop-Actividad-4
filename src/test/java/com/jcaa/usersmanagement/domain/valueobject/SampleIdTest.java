package com.jcaa.usersmanagement.domain.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.jcaa.usersmanagement.domain.exception.InvalidSampleIdException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SampleId")
class SampleIdTest {

  @Test
  @DisplayName("normaliza el valor eliminando espacios")
  void shouldTrimValue() {
    assertEquals("MUE-001", new SampleId("  MUE-001  ").value());
  }

  @Test
  @DisplayName("lanza InvalidSampleIdException cuando está vacío")
  void shouldThrowWhenEmpty() {
    assertThrows(InvalidSampleIdException.class, () -> new SampleId("   "));
  }

  @Test
  @DisplayName("lanza NullPointerException cuando es null")
  void shouldThrowWhenNull() {
    assertThrows(NullPointerException.class, () -> new SampleId(null));
  }
}
