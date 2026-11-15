package com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper;

import com.jcaa.usersmanagement.domain.enums.SampleStatus;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import com.jcaa.usersmanagement.domain.valueobject.SampleBatchCode;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import com.jcaa.usersmanagement.domain.valueobject.SampleProductName;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.dto.SamplePersistenceDto;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.entity.SampleEntity;
import lombok.experimental.UtilityClass;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class SamplePersistenceMapper {

  public SamplePersistenceDto fromModelToDto(final SampleModel sample) {
    return new SamplePersistenceDto(
        sample.getId().value(),
        sample.getProductName().value(),
        sample.getBatchCode().value(),
        sample.getReceivedDate().toString(),
        sample.getStatus().name(),
        null,
        null);
  }

  public SampleEntity fromResultSetToEntity(final ResultSet resultSet) throws SQLException {
    return new SampleEntity(
        resultSet.getString("id"),
        resultSet.getString("product_name"),
        resultSet.getString("batch_code"),
        resultSet.getString("received_date"),
        resultSet.getString("status"),
        resultSet.getString("created_at"),
        resultSet.getString("updated_at"));
  }

  public SampleModel fromEntityToModel(final SampleEntity entity) {
    return new SampleModel(
        new SampleId(entity.id()),
        new SampleProductName(entity.productName()),
        new SampleBatchCode(entity.batchCode()),
        LocalDate.parse(entity.receivedDate()),
        SampleStatus.fromString(entity.status()));
  }

  public SampleModel fromResultSetToModel(final ResultSet resultSet) throws SQLException {
    return fromEntityToModel(fromResultSetToEntity(resultSet));
  }

  public List<SampleModel> fromResultSetToModelList(final ResultSet resultSet)
      throws SQLException {
    final List<SampleModel> samples = new ArrayList<>();
    while (resultSet.next()) {
      samples.add(fromResultSetToModel(resultSet));
    }
    return samples;
  }
}
