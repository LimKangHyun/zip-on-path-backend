package egovframework.domain.report.dto;

import egovframework.domain.housing.entity.Housing;
import egovframework.domain.report.entity.Report;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
public class ReportPostRequest {
    private Long housingId;
    private String type;
    private String reason;
}
