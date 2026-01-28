package egovframework.domain.report.dto;

import java.time.LocalDateTime;

public record ReportResponse(
    Long id,
    Long housingId,
    String type,
    String reason,
    boolean resolved,
    LocalDateTime createdAt
) { }
