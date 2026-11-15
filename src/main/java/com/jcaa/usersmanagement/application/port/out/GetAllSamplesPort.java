package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.SampleModel;
import java.util.List;

public interface GetAllSamplesPort {
  List<SampleModel> getAll();
}
