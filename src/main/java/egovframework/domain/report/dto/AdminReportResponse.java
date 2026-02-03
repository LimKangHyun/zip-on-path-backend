package egovframework.domain.report.dto;

public record AdminReportResponse(
    Long id,
    Long housingId,
    String type,
    String reason,
    boolean resolved
) { }
