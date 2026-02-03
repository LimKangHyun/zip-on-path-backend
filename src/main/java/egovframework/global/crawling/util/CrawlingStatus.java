package egovframework.global.crawling.util;

import lombok.Getter;

@Getter
public enum CrawlingStatus {
    LH_CSV_SUCCESS("LH csv 파일 저장 성공"),
    LH_EXCEL_SUCCESS("LH xlsx 파일 저장 성공"),
    SH_CSV_SUCCESS("SH csv 파일 변환 성공"),
    SH_EXCEL_SUCCESS("LH xlsx 파일 저장 성공"),
    LH_CSV_FAIL("LH csv 파일 저장 실패"),
    LH_EXCEL_FAIL("LH xlsx 파일 저장 실패"),
    SH_CSV_FAIL("SH csv 파일 변환 실패"),
    SH_EXCEL_FAIL("LH xlsx 파일 저장 실패"),
    DUPLICATE("중복");

    private final String description;

    CrawlingStatus(String description) {
        this.description = description;
    }
}
