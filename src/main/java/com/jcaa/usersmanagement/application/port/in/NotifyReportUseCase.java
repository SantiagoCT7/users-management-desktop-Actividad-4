package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.domain.model.ExportedReport;

public interface NotifyReportUseCase {

  /** Never throws for mail problems: the failure is returned inside {@link NotificationOutcome}. */
  NotificationOutcome execute(ExportedReport report, String destinationEmail, String destinationName);
}
