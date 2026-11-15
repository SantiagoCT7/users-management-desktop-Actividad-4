package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.UpdateSampleUseCase;
import com.jcaa.usersmanagement.application.port.out.GetSampleByIdPort;
import com.jcaa.usersmanagement.application.port.out.UpdateSamplePort;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateSampleCommand;
import com.jcaa.usersmanagement.application.service.mapper.SampleApplicationMapper;
import com.jcaa.usersmanagement.domain.exception.SampleNotFoundException;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public final class UpdateSampleService implements UpdateSampleUseCase {

  private final UpdateSamplePort updateSamplePort;
  private final GetSampleByIdPort getSampleByIdPort;
  private final Validator validator;

  @Override
  public SampleModel execute(final UpdateSampleCommand command) {
    validateCommand(command);

    final SampleId sampleId = new SampleId(command.id());
    ensureSampleExists(sampleId);

    final SampleModel sampleToUpdate = SampleApplicationMapper.fromUpdateCommandToModel(command);
    return updateSamplePort.update(sampleToUpdate);
  }

  private void validateCommand(final UpdateSampleCommand command) {
    final Set<ConstraintViolation<UpdateSampleCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }

  private void ensureSampleExists(final SampleId sampleId) {
    getSampleByIdPort
        .getById(sampleId)
        .orElseThrow(() -> SampleNotFoundException.becauseIdWasNotFound(sampleId.value()));
  }
}
