package egovframework.domain.report.mapper;

import egovframework.domain.report.dto.ReportResponse;
import egovframework.domain.report.entity.Report;
import org.springframework.stereotype.Component;

@Component
public class ReportResolveMapper {

    public ReportResponse toResponse(Report report) {
        return new ReportResponse(
            report.getId(),
            report.getHousingId(),
            report.getType(),
            report.getReason(),
            report.isResolved(),
            report.getCreatedAt()
        );
    }
}
