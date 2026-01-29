package egovframework.domain.report.dto;

import java.time.LocalDateTime;

public record AdminReportResponse(
    Long id,
    Long housingId,
    String type,
    String reason,
    boolean resolved,
    LocalDateTime createdAt
) { }
