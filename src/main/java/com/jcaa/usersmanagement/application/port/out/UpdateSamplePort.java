package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.SampleModel;

public interface UpdateSamplePort {
  SampleModel update(SampleModel sample);
}
