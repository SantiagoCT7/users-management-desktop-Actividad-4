package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.domain.model.SampleModel;
import java.util.List;

public interface GetAllSamplesUseCase {
  List<SampleModel> execute();
}
