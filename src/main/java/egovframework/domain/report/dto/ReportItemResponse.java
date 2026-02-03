package egovframework.domain.report.dto;

import java.time.LocalDateTime;

public record ReportItemResponse(
    Long reportId,
    String type,
    String announceName,
    Long housingId,
    String housingName,
    LocalDateTime startDate,
    LocalDateTime endDate,
    boolean resolved
) { }
