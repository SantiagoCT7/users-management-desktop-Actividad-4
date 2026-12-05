package com.jcaa.usersmanagement.application.service;
import com.jcaa.usersmanagement.application.port.out.LaboratoryQueryPort;
import com.jcaa.usersmanagement.application.service.report.ReportResult;
import lombok.RequiredArgsConstructor;
@RequiredArgsConstructor
public final class GenerateLaboratoryReportService {
  private final LaboratoryQueryPort queryPort;
  public ReportResult execute(int queryNumber, String filter) { return queryPort.execute(queryNumber, filter); }
}
