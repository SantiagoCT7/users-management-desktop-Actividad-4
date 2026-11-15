package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.command.UpdateSampleCommand;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface UpdateSampleUseCase {
  SampleModel execute(@NotNull @Valid UpdateSampleCommand command);
}
