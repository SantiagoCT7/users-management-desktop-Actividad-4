package com.jcaa.usersmanagement.application.port.out;
import com.jcaa.usersmanagement.application.service.report.ReportResult;
public interface LaboratoryQueryPort {
  ReportResult execute(int queryNumber, String filter);
}
