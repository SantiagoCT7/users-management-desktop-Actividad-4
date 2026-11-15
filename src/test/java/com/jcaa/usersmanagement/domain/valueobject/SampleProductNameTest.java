package com.jcaa.usersmanagement.domain.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.jcaa.usersmanagement.domain.exception.InvalidSampleProductNameException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SampleProductName")
class SampleProductNameTest {

  @Test
  @DisplayName("acepta un nombre válido y lo normaliza")
  void shouldAcceptValidName() {
    assertEquals("Leche UHT", new SampleProductName(" Leche UHT ").value());
  }

  @Test
  @DisplayName("lanza excepción cuando está vacío")
  void shouldThrowWhenEmpty() {
    assertThrows(InvalidSampleProductNameException.class, () -> new SampleProductName(" "));
  }

  @Test
  @DisplayName("lanza excepción cuando tiene menos de 3 caracteres")
  void shouldThrowWhenTooShort() {
    assertThrows(InvalidSampleProductNameException.class, () -> new SampleProductName("ab"));
  }
}
