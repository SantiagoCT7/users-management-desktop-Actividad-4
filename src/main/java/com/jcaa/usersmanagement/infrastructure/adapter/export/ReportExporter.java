package com.jcaa.usersmanagement.infrastructure.adapter.export;
import com.jcaa.usersmanagement.application.service.report.ReportResult;
import java.nio.file.Path;
public interface ReportExporter { Path export(ReportResult report, Path directory) throws Exception; String extension(); }
