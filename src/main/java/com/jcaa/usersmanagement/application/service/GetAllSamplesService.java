package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetAllSamplesUseCase;
import com.jcaa.usersmanagement.application.port.out.GetAllSamplesPort;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class GetAllSamplesService implements GetAllSamplesUseCase {

  private final GetAllSamplesPort getAllSamplesPort;

  @Override
  public List<SampleModel> execute() {
    return getAllSamplesPort.getAll();
  }
}
