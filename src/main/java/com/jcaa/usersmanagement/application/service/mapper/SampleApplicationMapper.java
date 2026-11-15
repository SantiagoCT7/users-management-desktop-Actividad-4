package com.jcaa.usersmanagement.application.service.mapper;

import com.jcaa.usersmanagement.application.service.dto.command.CreateSampleCommand;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteSampleCommand;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateSampleCommand;
import com.jcaa.usersmanagement.application.service.dto.query.GetSampleByIdQuery;
import com.jcaa.usersmanagement.domain.enums.SampleStatus;
import com.jcaa.usersmanagement.domain.exception.InvalidSampleReceivedDateException;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import com.jcaa.usersmanagement.domain.valueobject.SampleBatchCode;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import com.jcaa.usersmanagement.domain.valueobject.SampleProductName;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import lombok.experimental.UtilityClass;

@UtilityClass
public class SampleApplicationMapper {

  public SampleModel fromCreateCommandToModel(final CreateSampleCommand command) {
    return SampleModel.create(
        new SampleId(command.id()),
        new SampleProductName(command.productName()),
        new SampleBatchCode(command.batchCode()),
        parseDate(command.receivedDate()));
  }

  public SampleModel fromUpdateCommandToModel(final UpdateSampleCommand command) {
    return new SampleModel(
        new SampleId(command.id()),
        new SampleProductName(command.productName()),
        new SampleBatchCode(command.batchCode()),
        parseDate(command.receivedDate()),
        SampleStatus.fromString(command.status()));
  }

  public SampleId fromGetSampleByIdQueryToSampleId(final GetSampleByIdQuery query) {
    return new SampleId(query.id());
  }

  public SampleId fromDeleteCommandToSampleId(final DeleteSampleCommand command) {
    return new SampleId(command.id());
  }

  private LocalDate parseDate(final String value) {
    try {
      return LocalDate.parse(value);
    } catch (final DateTimeParseException exception) {
      throw InvalidSampleReceivedDateException.becauseFormatIsInvalid(value);
    }
  }
}
