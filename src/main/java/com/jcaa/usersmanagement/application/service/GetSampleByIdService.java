package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetSampleByIdUseCase;
import com.jcaa.usersmanagement.application.port.out.GetSampleByIdPort;
import com.jcaa.usersmanagement.application.service.dto.query.GetSampleByIdQuery;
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
public final class GetSampleByIdService implements GetSampleByIdUseCase {

  private final GetSampleByIdPort getSampleByIdPort;
  private final Validator validator;

  @Override
  public SampleModel execute(final GetSampleByIdQuery query) {
    validateQuery(query);

    final SampleId sampleId = SampleApplicationMapper.fromGetSampleByIdQueryToSampleId(query);
    return getSampleByIdPort
        .getById(sampleId)
        .orElseThrow(() -> SampleNotFoundException.becauseIdWasNotFound(sampleId.value()));
  }

  private void validateQuery(final GetSampleByIdQuery query) {
    final Set<ConstraintViolation<GetSampleByIdQuery>> violations = validator.validate(query);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
