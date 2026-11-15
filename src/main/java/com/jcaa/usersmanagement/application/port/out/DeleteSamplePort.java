package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.valueobject.SampleId;

public interface DeleteSamplePort {
  void delete(SampleId sampleId);
}
