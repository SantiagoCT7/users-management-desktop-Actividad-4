package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.DeleteSampleUseCase;
import com.jcaa.usersmanagement.application.port.out.DeleteSamplePort;
import com.jcaa.usersmanagement.application.port.out.GetSampleByIdPort;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteSampleCommand;
import com.jcaa.usersmanagement.application.service.mapper.SampleApplicationMapper;
import com.jcaa.usersmanagement.domain.exception.SampleNotFoundException;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public final class DeleteSampleService implements DeleteSampleUseCase {

  private final DeleteSamplePort deleteSamplePort;
  private final GetSampleByIdPort getSampleByIdPort;
  private final Validator validator;

  @Override
  public void execute(final DeleteSampleCommand command) {
    validateCommand(command);

    final SampleId sampleId = SampleApplicationMapper.fromDeleteCommandToSampleId(command);
    ensureSampleExists(sampleId);
    deleteSamplePort.delete(sampleId);
  }

  private void validateCommand(final DeleteSampleCommand command) {
    final Set<ConstraintViolation<DeleteSampleCommand>> violations = validator.validate(command);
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
