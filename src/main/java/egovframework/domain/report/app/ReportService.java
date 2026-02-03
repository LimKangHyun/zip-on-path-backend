package egovframework.domain.report.app;

import egovframework.domain.housing.dao.HousingRepository;
import egovframework.domain.housing.entity.Housing;
import egovframework.domain.report.dao.ReportRepository;
import egovframework.domain.report.dto.AdminReportResponse;
import egovframework.domain.report.dto.ReportItemListResponse;
import egovframework.domain.report.dto.ReportItemResponse;
import egovframework.domain.report.dto.ReportPostRequest;
import egovframework.domain.report.entity.Report;
import egovframework.domain.report.mapper.ReportMapper;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.HousingErrorCode;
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
    private final HousingRepository housingRepository;
    private final ReportMapper reportMapper;

    public ReportItemListResponse getReportList(Pageable pageable) {

        Page<ReportItemResponse> reportPage = reportRepository.findReportSummaries(pageable);

        List<ReportItemResponse> reportSummaryList = reportPage.getContent();

        return new ReportItemListResponse(reportSummaryList, reportPage.getTotalElements());
    }

    public AdminReportResponse resolveReport(Long id) {

        Report report = reportRepository.findById(id)
            .orElseThrow(() -> new CustomException(ReportErrorCode.REPORT_NOT_FOUND));

        report.resolve();

        Report resolvedReport = reportRepository.save(report);

        return reportMapper.toReportResponse(resolvedReport);
    }

    public AdminReportResponse getReport(Long id) {
        Report report = reportRepository.findById(id)
            .orElseThrow(() -> new CustomException(ReportErrorCode.REPORT_NOT_FOUND));

        return reportMapper.toReportResponse(report);
    }


    public Long createReport(ReportPostRequest reportPostRequest) {
        Housing reportHousing = null;
        if(reportPostRequest.getType().equals("info")) {
            reportHousing = housingRepository.findById(reportPostRequest.getHousingId())
                .orElseThrow(() -> new CustomException(HousingErrorCode.HOUSING_NOT_FOUND));
        }
        Report report = new Report(reportHousing, reportPostRequest.getType(), reportPostRequest.getReason());
        Report savedReport = reportRepository.save(report);
        return savedReport.getId();
    }
}
