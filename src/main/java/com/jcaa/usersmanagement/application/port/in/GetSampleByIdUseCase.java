package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.query.GetSampleByIdQuery;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface GetSampleByIdUseCase {
  SampleModel execute(@NotNull @Valid GetSampleByIdQuery query);
}
