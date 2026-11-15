package com.jcaa.usersmanagement.domain.model;

import com.jcaa.usersmanagement.domain.enums.SampleStatus;
import com.jcaa.usersmanagement.domain.valueobject.SampleBatchCode;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import com.jcaa.usersmanagement.domain.valueobject.SampleProductName;
import java.time.LocalDate;
import lombok.Value;

/**
 * Muestra tomada de un lote de producto, sobre la cual el laboratorio de control de calidad
 * realiza uno o varios ensayos. El id es el código único asignado por el jefe de laboratorio.
 */
@Value
public class SampleModel {

  SampleId id;
  SampleProductName productName;
  SampleBatchCode batchCode;
  LocalDate receivedDate;
  SampleStatus status;

  public static SampleModel create(
      final SampleId id,
      final SampleProductName productName,
      final SampleBatchCode batchCode,
      final LocalDate receivedDate) {
    return new SampleModel(id, productName, batchCode, receivedDate, SampleStatus.RECEIVED);
  }

  public SampleModel startAnalysis() {
    return new SampleModel(id, productName, batchCode, receivedDate, SampleStatus.IN_ANALYSIS);
  }

  public SampleModel markAsAnalyzed() {
    return new SampleModel(id, productName, batchCode, receivedDate, SampleStatus.ANALYZED);
  }

  public SampleModel discard() {
    return new SampleModel(id, productName, batchCode, receivedDate, SampleStatus.DISCARDED);
  }
}
