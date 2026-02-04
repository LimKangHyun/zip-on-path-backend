package egovframework.domain.report.dto;

import java.util.List;

public record ReportItemListResponse(
    List<ReportItemResponse> content,
    int pageNumber,
    int pageSize,
    boolean first,
    boolean last,
    int totalPages,
    long totalElements,
    int numberOfElements,
    boolean empty
) {
    public static ReportItemListResponse fromPage(org.springframework.data.domain.Page<ReportItemResponse> page) {
    return new ReportItemListResponse(
        page.getContent(),
        page.getNumber(),
        page.getSize(),
        page.isFirst(),
        page.isLast(),
        page.getTotalPages(),
        page.getTotalElements(),
        page.getNumberOfElements(),
        page.isEmpty()
    );
}
}