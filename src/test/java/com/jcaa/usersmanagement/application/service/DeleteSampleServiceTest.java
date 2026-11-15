package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jcaa.usersmanagement.application.port.out.DeleteSamplePort;
import com.jcaa.usersmanagement.application.port.out.GetSampleByIdPort;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteSampleCommand;
import com.jcaa.usersmanagement.domain.enums.SampleStatus;
import com.jcaa.usersmanagement.domain.exception.SampleNotFoundException;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import com.jcaa.usersmanagement.domain.valueobject.SampleBatchCode;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import com.jcaa.usersmanagement.domain.valueobject.SampleProductName;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("DeleteSampleService")
@ExtendWith(MockitoExtension.class)
class DeleteSampleServiceTest {

  @Mock private DeleteSamplePort deleteSamplePort;
  @Mock private GetSampleByIdPort getSampleByIdPort;

  private DeleteSampleService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      service =
          new DeleteSampleService(
              deleteSamplePort, getSampleByIdPort, validatorFactory.getValidator());
    }
  }

  @Test
  @DisplayName("execute() elimina la muestra cuando existe")
  void shouldDeleteWhenSampleExists() {
    final SampleModel sample =
        new SampleModel(
            new SampleId("MUE-001"),
            new SampleProductName("Leche UHT"),
            new SampleBatchCode("LOTE-1"),
            LocalDate.of(2026, 11, 2),
            SampleStatus.RECEIVED);
    when(getSampleByIdPort.getById(any(SampleId.class))).thenReturn(Optional.of(sample));

    service.execute(new DeleteSampleCommand("MUE-001"));

    verify(deleteSamplePort).delete(new SampleId("MUE-001"));
  }

  @Test
  @DisplayName("execute() lanza SampleNotFoundException cuando no existe")
  void shouldThrowWhenSampleDoesNotExist() {
    when(getSampleByIdPort.getById(any(SampleId.class))).thenReturn(Optional.empty());

    assertThrows(
        SampleNotFoundException.class, () -> service.execute(new DeleteSampleCommand("X-1")));
    verify(deleteSamplePort, never()).delete(any());
  }
}
