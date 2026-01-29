package egovframework.domain.report.api;

import egovframework.domain.report.app.ReportService;
import egovframework.domain.report.dto.ReportListResponse;
import egovframework.domain.report.dto.ReportResolveRequest;
import egovframework.domain.report.dto.ReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/reports")
    public ReportListResponse getReports(
        @PageableDefault(sort = "id", direction = Sort.Direction.DESC)
        Pageable pageable) {
        return reportService.getReportList(pageable);
    }

    @PutMapping
    public ResponseEntity<ReportResponse> resolveReport(@RequestBody ReportResolveRequest req) {
        return ResponseEntity
            .ok()
            .body(reportService.resolveReport(req.id()));
    }
}