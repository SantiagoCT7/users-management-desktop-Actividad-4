package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.mapper;

import com.jcaa.usersmanagement.application.service.dto.command.CreateSampleCommand;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteSampleCommand;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateSampleCommand;
import com.jcaa.usersmanagement.application.service.dto.query.GetSampleByIdQuery;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CreateSampleRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.SampleResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.UpdateSampleRequest;

import java.util.List;

public final class SampleDesktopMapper {

  private SampleDesktopMapper() {}

  public static CreateSampleCommand toCreateCommand(final CreateSampleRequest request) {
    return new CreateSampleCommand(
        request.id(), request.productName(), request.batchCode(), request.receivedDate());
  }

  public static UpdateSampleCommand toUpdateCommand(final UpdateSampleRequest request) {
    return new UpdateSampleCommand(
        request.id(),
        request.productName(),
        request.batchCode(),
        request.receivedDate(),
        request.status());
  }

  public static DeleteSampleCommand toDeleteCommand(final String id) {
    return new DeleteSampleCommand(id);
  }

  public static GetSampleByIdQuery toGetByIdQuery(final String id) {
    return new GetSampleByIdQuery(id);
  }

  public static SampleResponse toResponse(final SampleModel sample) {
    return new SampleResponse(
        sample.getId().value(),
        sample.getProductName().value(),
        sample.getBatchCode().value(),
        sample.getReceivedDate().toString(),
        sample.getStatus().name());
  }

  public static List<SampleResponse> toResponseList(final List<SampleModel> samples) {
    return samples.stream().map(SampleDesktopMapper::toResponse).toList();
  }
}
