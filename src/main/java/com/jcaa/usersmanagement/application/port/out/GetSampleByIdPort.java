package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.SampleModel;
import com.jcaa.usersmanagement.domain.valueobject.SampleId;
import java.util.Optional;

public interface GetSampleByIdPort {
  Optional<SampleModel> getById(SampleId sampleId);
}
