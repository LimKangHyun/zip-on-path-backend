package egovframework.domain.report.api;

import egovframework.domain.report.app.ReportService;
import egovframework.domain.report.dto.ReportItemListResponse;
import egovframework.domain.report.dto.ReportPostRequest;
import egovframework.domain.report.dto.ReportResolveRequest;
import egovframework.domain.report.dto.AdminReportResponse;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequiredArgsConstructor
@RequestMapping("/report")
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public ResponseEntity<ReportItemListResponse> getReports(
        @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(reportService.getReportList(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminReportResponse> getReport(@RequestParam Long id) {
        return ResponseEntity.ok(reportService.getReport(id));
    }

    @PutMapping
    public ResponseEntity<AdminReportResponse> resolveReport(@RequestBody ReportResolveRequest req) {
        return ResponseEntity
            .ok()
            .body(reportService.resolveReport(req.id()));
    }

    @PostMapping
    public ResponseEntity<Void> postReport(@RequestBody ReportPostRequest reportPostRequest) {

        Long generatedId = reportService.createReport(reportPostRequest);
        URI location = ServletUriComponentsBuilder
                           .fromCurrentRequest()
                           .path("/{id}")
                           .buildAndExpand(generatedId)
                           .toUri();
        return ResponseEntity.created(location).build();
    }
}