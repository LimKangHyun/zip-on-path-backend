package egovframework.domain.report.app;

import egovframework.domain.report.dao.ReportRepository;
import egovframework.domain.report.dto.ReportListResponse;
import egovframework.domain.report.dto.ReportResponse;
import egovframework.domain.report.entity.Report;
import egovframework.domain.report.mapper.ReportResolveMapper;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ReportErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final ReportResolveMapper reportResolveMapper;

    public ReportListResponse getReportList(Pageable pageable) {

        Page<Report> reportPage = reportRepository.findAll(pageable);

        List<ReportResponse> responseList = reportPage.getContent().stream()
            .map(reportResolveMapper::toResponse)
            .toList();

        return new ReportListResponse(responseList, reportPage.getTotalElements());
    }

    public ReportResponse resolveReport(Long id) {

        Report report = reportRepository.findById(id)
            .orElseThrow(() -> new CustomException(ReportErrorCode.REPORT_NOT_FOUND));

        report.resolve();

        Report resolvedReport = reportRepository.save(report);

        return reportResolveMapper.toResponse(resolvedReport);
    }
}
