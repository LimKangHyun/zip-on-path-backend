package egovframework.domain.report.mapper;

import egovframework.domain.report.dto.AdminReportResponse;
import egovframework.domain.report.entity.Report;
import org.springframework.stereotype.Component;

@Component
public class ReportMapper {

    public AdminReportResponse toReportResponse (Report report) {
        return new AdminReportResponse(
            report.getId(),
            report.getHousingId(),
            report.getType(),
            report.getReason(),
            report.isResolved(),
            report.getCreatedAt()
        );
    }
}
