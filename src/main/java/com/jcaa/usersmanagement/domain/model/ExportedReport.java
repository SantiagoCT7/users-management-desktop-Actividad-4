package com.jcaa.usersmanagement.domain.model;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * Evidence that a {@link ReportResult} was written to disk in a given format.
 *
 * @param reportCode code of the query that produced the data
 * @param reportTitle human readable name of the query
 * @param format format chosen by the user
 * @param file absolute path of the generated file
 * @param recordCount number of records written
 * @param generatedAt moment the query was executed
 */
public record ExportedReport(
    String reportCode,
    String reportTitle,
    ExportFormat format,
    Path file,
    int recordCount,
    LocalDateTime generatedAt) {}
