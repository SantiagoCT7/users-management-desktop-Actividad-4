package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.DeleteSamplePort;
import com.jcaa.usersmanagement.application.port.out.GetAllSamplesPort;
import com.jcaa.usersmanagement.application.port.out.GetSampleByIdPort;
import com.jcaa.usersmanagement.application.port.out.SaveSamplePort;
import com.jcaa.usersmanagement.application.port.out.UpdateSamplePort;
import com.jcaa.usersmanagement.domain.exception.SampleNotFoundException;
import com.jcaa.usersmanagement.domain.model.SampleModel;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.dto.SamplePersistenceDto;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.SamplePersistenceException;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper.SamplePersistenceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Adaptador de persistencia (JDBC puro, sin ORM) para la entidad Sample sobre MySQL. */
@Log
@RequiredArgsConstructor
public final class SampleRepositoryMySQL
    implements SaveSamplePort,
        UpdateSamplePort,
        GetSampleByIdPort,
        GetAllSamplesPort,
        DeleteSamplePort {

  private static final String SQL_INSERT =
      "INSERT INTO samples "
      + "(id, product_name, batch_code, received_date, status, created_at, updated_at) "
      + "VALUES (?, ?, ?, ?, ?, NOW(), NOW())";

  private static final String SQL_UPDATE =
      "UPDATE samples SET product_name = ?, batch_code = ?, received_date = ?, status = ?, "
      + "updated_at = NOW() "
      + "WHERE id = ?";

  private static final String SQL_SELECT_BY_ID =
      "SELECT id, product_name, batch_code, received_date, status, created_at, updated_at "
      + "FROM samples "
      + "WHERE id = ? LIMIT 1";

  private static final String SQL_SELECT_ALL =
      "SELECT id, product_name, batch_code, received_date, status, created_at, updated_at "
      + "FROM samples "
      + "ORDER BY received_date DESC, id ASC";

  private static final String SQL_DELETE =
      "DELETE FROM samples "
      + "WHERE id = ?";

  private final Connection connection;

  @Override
  public SampleModel save(final SampleModel sample) {
    final SamplePersistenceDto dto = SamplePersistenceMapper.fromModelToDto(sample);
    executeSave(dto);
    return findByIdOrFail(sample.getId());
  }

  @Override
  public SampleModel update(final SampleModel sample) {
    final SamplePersistenceDto dto = SamplePersistenceMapper.fromModelToDto(sample);
    executeUpdate(dto);
    return findByIdOrFail(sample.getId());
  }

  @Override
  public Optional<SampleModel> getById(final SampleId sampleId) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_ID)) {
      statement.setString(1, sampleId.value());
      final ResultSet resultSet = statement.executeQuery();
      if (!resultSet.next()) {
        return Optional.empty();
      }
      return Optional.of(SamplePersistenceMapper.fromResultSetToModel(resultSet));
    } catch (final SQLException exception) {
      throw SamplePersistenceException.becauseFindByIdFailed(sampleId.value(), exception);
    }
  }

  @Override
  public List<SampleModel> getAll() {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_SELECT_ALL)) {
      final ResultSet resultSet = statement.executeQuery();
      return SamplePersistenceMapper.fromResultSetToModelList(resultSet);
    } catch (final SQLException exception) {
      throw SamplePersistenceException.becauseFindAllFailed(exception);
    }
  }

  @Override
  public void delete(final SampleId sampleId) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
      statement.setString(1, sampleId.value());
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw SamplePersistenceException.becauseDeleteFailed(sampleId.value(), exception);
    }
  }

  private void executeSave(final SamplePersistenceDto dto) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
      statement.setString(1, dto.id());
      statement.setString(2, dto.productName());
      statement.setString(3, dto.batchCode());
      statement.setDate(4, Date.valueOf(LocalDate.parse(dto.receivedDate())));
      statement.setString(5, dto.status());
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw SamplePersistenceException.becauseSaveFailed(dto.id(), exception);
    }
  }

  private void executeUpdate(final SamplePersistenceDto dto) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
      statement.setString(1, dto.productName());
      statement.setString(2, dto.batchCode());
      statement.setDate(3, Date.valueOf(LocalDate.parse(dto.receivedDate())));
      statement.setString(4, dto.status());
      statement.setString(5, dto.id());
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw SamplePersistenceException.becauseUpdateFailed(dto.id(), exception);
    }
  }

  private SampleModel findByIdOrFail(final SampleId sampleId) {
    return getById(sampleId)
        .orElseThrow(() -> SampleNotFoundException.becauseIdWasNotFound(sampleId.value()));
  }
}
