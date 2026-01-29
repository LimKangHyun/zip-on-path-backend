package egovframework.domain.report.api;

import egovframework.domain.report.app.ReportService;
import egovframework.domain.report.dto.ReportItemListResponse;
import egovframework.domain.report.dto.ReportResolveRequest;
import egovframework.domain.report.dto.AdminReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/report")
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public ReportItemListResponse getReports(
        @PageableDefault(sort = "id", direction = Sort.Direction.DESC)
        Pageable pageable) {
        return reportService.getReportList(pageable);
    }

    @GetMapping("/{id}")
    public AdminReportResponse getReport(@PathVariable Long id) {
        return reportService.getReport(id);
    }

    @PutMapping
    public ResponseEntity<AdminReportResponse> resolveReport(@RequestBody ReportResolveRequest req) {
        return ResponseEntity
            .ok()
            .body(reportService.resolveReport(req.id()));
    }
}