package egovframework.domain.report.app;

import egovframework.domain.report.dao.ReportRepository;
import egovframework.domain.report.dto.ReportListResponse;
import egovframework.domain.report.dto.ReportResponse;
import egovframework.domain.report.entity.Report;
import egovframework.domain.report.mapper.ReportResolveMapper;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ReportErrorCode;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final ReportResolveMapper reportResolveMapper;

    public ReportListResponse getReportList() {

        List<Report> reportList = reportRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));

        List<ReportResponse> responseList = reportList.stream()
            .map(report -> new ReportResponse(
                report.getId(),
                report.getHousingId(),
                report.getType(),
                report.getReason(),
                report.isResolved(),
                report.getCreatedAt()
            ))
            .collect(Collectors.toList());

        return new ReportListResponse(responseList, reportList.size());
    }

    public ReportResponse resolveReport(Long id) {

        Report report = reportRepository.findById(id)
            .orElseThrow(() -> new CustomException(ReportErrorCode.REPORT_NOT_FOUND));

        report.resolve();

        Report resolvedReport = reportRepository.save(report);

        return reportResolveMapper.toResponse(resolvedReport);
    }
}
