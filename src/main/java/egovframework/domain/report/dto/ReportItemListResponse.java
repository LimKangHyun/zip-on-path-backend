package egovframework.domain.report.dto;

import java.util.List;

public record ReportItemListResponse(
    List<ReportItemResponse> reportList,
    long totalCount
) { }