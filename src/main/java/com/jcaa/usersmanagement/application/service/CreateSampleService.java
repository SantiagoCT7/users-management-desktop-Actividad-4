package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.CreateSampleUseCase;
import com.jcaa.usersmanagement.application.port.out.GetSampleByIdPort;
import com.jcaa.usersmanagement.application.port.out.SaveSamplePort;
import com.jcaa.usersmanagement.application.service.dto.command.CreateSampleCommand;
import com.jcaa.usersmanagement.application.service.mapper.SampleApplicationMapper;
import com.jcaa.usersmanagement.domain.exception.SampleAlreadyExistsException;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public final class CreateSampleService implements CreateSampleUseCase {

  private final SaveSamplePort saveSamplePort;
  private final GetSampleByIdPort getSampleByIdPort;
  private final Validator validator;

  @Override
  public SampleModel execute(final CreateSampleCommand command) {
    validateCommand(command);

    final SampleId sampleId = new SampleId(command.id());
    ensureIdIsNotTaken(sampleId);

    final SampleModel sampleToSave = SampleApplicationMapper.fromCreateCommandToModel(command);
    return saveSamplePort.save(sampleToSave);
  }

  private void validateCommand(final CreateSampleCommand command) {
    final Set<ConstraintViolation<CreateSampleCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }

  private void ensureIdIsNotTaken(final SampleId sampleId) {
    getSampleByIdPort
        .getById(sampleId)
        .ifPresent(
            ignored -> {
              throw SampleAlreadyExistsException.becauseIdAlreadyExists(sampleId.value());
            });
  }
}
