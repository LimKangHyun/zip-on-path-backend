package egovframework.domain.report.dto;

import lombok.Getter;

@Getter
public class ReportPostRequest {
    private Long housingId;
    private String type;
    private boolean resolved;
    private String reason;
}
