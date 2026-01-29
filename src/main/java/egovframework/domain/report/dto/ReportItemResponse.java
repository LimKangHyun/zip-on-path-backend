package egovframework.domain.report.dto;

import java.time.LocalDate;

public record ReportItemResponse(
    Long reportId,
    String type,
    String announceName,
    String housingName,
    LocalDate startDate,
    LocalDate endDate,
    boolean resolved
) { }
