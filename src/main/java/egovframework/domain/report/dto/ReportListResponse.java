package egovframework.domain.report.dto;

import java.util.List;

public record ReportListResponse(
    List<ReportResponse> reportList,
    long totalCount
) { }