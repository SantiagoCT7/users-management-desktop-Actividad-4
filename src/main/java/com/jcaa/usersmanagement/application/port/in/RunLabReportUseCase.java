package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.query.LabReportRequest;
import com.jcaa.usersmanagement.domain.model.ReportResult;

public interface RunLabReportUseCase {
  ReportResult execute(LabReportRequest request);
}
