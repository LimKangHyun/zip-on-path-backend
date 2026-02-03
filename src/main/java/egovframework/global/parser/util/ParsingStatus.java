package egovframework.global.parser.util;

import lombok.Getter;

@Getter
public enum ParsingStatus {
    LH_ANNOUNCE_TABLE_SUCCESS("LH csv 파일 Announce 테이블 변환 성공"),
    LH_HOUSING_TABLE_SUCCESS("LH xlsx 파일 Housing 테이블 변환 성공"),
    SH_ANNOUNCE_TABLE_SUCCESS("SH csv Announce 테이블 변환 성공"),
    SH_HOUSING_TABLE_SUCCESS("LH xlsx Housing 테이블 변환 성공"),
    LH_ANNOUNCE_TABLE_FAILED("LH csv 파일 Announce 테이블 변환 실패"),
    LH_HOUSING_TABLE_FAILED("LH xlsx 파일 Housing 테이블 변환 실패"),
    SH_ANNOUNCE_TABLE_FAILED("SH csv 파일 Announce 테이블 변환 실패"),
    SH_HOUSING_TABLE_FAILED("LH xlsx 파일 Housing 테이블 변환 실패"),
    DUPLICATE("중복");

    private final String description;

    ParsingStatus(String description) {
        this.description = description;
    }
}