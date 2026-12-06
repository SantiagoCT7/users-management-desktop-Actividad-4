package com.jcaa.usersmanagement.application.service.dto.query;

import com.jcaa.usersmanagement.domain.enums.LabReportType;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Request to run one of the laboratory queries.
 *
 * @param type query to execute
 * @param arguments raw filter values typed by the user, keyed by {@code ReportParameter#name()};
 *     blank values mean "use the default"
 */
public record LabReportRequest(LabReportType type, Map<String, String> arguments) {

  public LabReportRequest {
    Objects.requireNonNull(type, "type");
    arguments = Map.copyOf(new LinkedHashMap<>(arguments == null ? Map.of() : arguments));
  }
}
