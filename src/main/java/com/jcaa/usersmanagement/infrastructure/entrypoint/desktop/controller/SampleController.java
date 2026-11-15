package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.CreateSampleUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteSampleUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllSamplesUseCase;
import com.jcaa.usersmanagement.application.port.in.GetSampleByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateSampleUseCase;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CreateSampleRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.SampleResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.UpdateSampleRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.mapper.SampleDesktopMapper;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class SampleController {

  private final CreateSampleUseCase createSampleUseCase;
  private final UpdateSampleUseCase updateSampleUseCase;
  private final DeleteSampleUseCase deleteSampleUseCase;
  private final GetSampleByIdUseCase getSampleByIdUseCase;
  private final GetAllSamplesUseCase getAllSamplesUseCase;

  public List<SampleResponse> listAllSamples() {
    final var samples = getAllSamplesUseCase.execute();
    return SampleDesktopMapper.toResponseList(samples);
  }

  public SampleResponse findSampleById(final String id) {
    final var query = SampleDesktopMapper.toGetByIdQuery(id);
    final var sample = getSampleByIdUseCase.execute(query);
    return SampleDesktopMapper.toResponse(sample);
  }

  public SampleResponse createSample(final CreateSampleRequest request) {
    final var command = SampleDesktopMapper.toCreateCommand(request);
    final var sample = createSampleUseCase.execute(command);
    return SampleDesktopMapper.toResponse(sample);
  }

  public SampleResponse updateSample(final UpdateSampleRequest request) {
    final var command = SampleDesktopMapper.toUpdateCommand(request);
    final var sample = updateSampleUseCase.execute(command);
    return SampleDesktopMapper.toResponse(sample);
  }

  public void deleteSample(final String id) {
    final var command = SampleDesktopMapper.toDeleteCommand(id);
    deleteSampleUseCase.execute(command);
  }
}
