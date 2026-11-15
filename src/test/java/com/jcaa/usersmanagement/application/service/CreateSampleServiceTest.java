package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jcaa.usersmanagement.application.port.out.GetSampleByIdPort;
import com.jcaa.usersmanagement.application.port.out.SaveSamplePort;
import com.jcaa.usersmanagement.application.service.dto.command.CreateSampleCommand;
import com.jcaa.usersmanagement.domain.enums.SampleStatus;
import com.jcaa.usersmanagement.domain.exception.SampleAlreadyExistsException;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import com.jcaa.usersmanagement.domain.valueobject.SampleBatchCode;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import com.jcaa.usersmanagement.domain.valueobject.SampleProductName;
import jakarta.validation.ConstraintViolationException;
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

@DisplayName("CreateSampleService")
@ExtendWith(MockitoExtension.class)
class CreateSampleServiceTest {

  @Mock private SaveSamplePort saveSamplePort;
  @Mock private GetSampleByIdPort getSampleByIdPort;

  private CreateSampleService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      service =
          new CreateSampleService(saveSamplePort, getSampleByIdPort, validatorFactory.getValidator());
    }
  }

  private static SampleModel aSample() {
    return new SampleModel(
        new SampleId("MUE-001"),
        new SampleProductName("Leche UHT"),
        new SampleBatchCode("LOTE-1"),
        LocalDate.of(2026, 11, 2),
        SampleStatus.RECEIVED);
  }

  @Test
  @DisplayName("execute() guarda y retorna la muestra cuando el código no existe")
  void shouldSaveSampleWhenIdIsFree() {
    final CreateSampleCommand command =
        new CreateSampleCommand("MUE-001", "Leche UHT", "LOTE-1", "2026-11-02");
    when(getSampleByIdPort.getById(any(SampleId.class))).thenReturn(Optional.empty());
    when(saveSamplePort.save(any(SampleModel.class))).thenReturn(aSample());

    final SampleModel result = service.execute(command);

    assertEquals("MUE-001", result.getId().value());
    assertEquals(SampleStatus.RECEIVED, result.getStatus());
    verify(saveSamplePort).save(any(SampleModel.class));
  }

  @Test
  @DisplayName("execute() lanza SampleAlreadyExistsException si el código ya existe")
  void shouldThrowWhenIdAlreadyExists() {
    final CreateSampleCommand command =
        new CreateSampleCommand("MUE-001", "Leche UHT", "LOTE-1", "2026-11-02");
    when(getSampleByIdPort.getById(any(SampleId.class))).thenReturn(Optional.of(aSample()));

    assertThrows(SampleAlreadyExistsException.class, () -> service.execute(command));
    verify(saveSamplePort, never()).save(any());
  }

  @Test
  @DisplayName("execute() lanza ConstraintViolationException con fecha de formato inválido")
  void shouldThrowWhenDateFormatIsInvalid() {
    final CreateSampleCommand command =
        new CreateSampleCommand("MUE-001", "Leche UHT", "LOTE-1", "02/11/2026");

    assertThrows(ConstraintViolationException.class, () -> service.execute(command));
    verify(saveSamplePort, never()).save(any());
  }
}
