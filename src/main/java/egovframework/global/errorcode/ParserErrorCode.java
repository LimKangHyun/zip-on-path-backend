package egovframework.global.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ParserErrorCode implements ErrorCode {

    PARSE_HTML_STRUCTURE_ERROR("E500001", HttpStatus.INTERNAL_SERVER_ERROR,
        "HTML 구조를 분석하는 중 오류가 발생했습니다."),
    PARSE_DATE_FORMAT_ERROR("E500002", HttpStatus.INTERNAL_SERVER_ERROR, "날짜 형식이 올바르지 않습니다."),
    PARSE_INVALID_DATE_ERROR("E500003", HttpStatus.INTERNAL_SERVER_ERROR, "날짜 문자열이 비어있습니다."),
    PARSE_MISSING_DATA_ERROR("E500004", HttpStatus.BAD_REQUEST, "필수 데이터가 누락되었습니다."),
    PARSE_MISSING_COLUMN_ERROR("E500007", HttpStatus.BAD_REQUEST, "필수 컬럼이 누락되었습니다."),
    PARSE_FILE_READ_ERROR("E500005", HttpStatus.INTERNAL_SERVER_ERROR, "CSV 파일을 읽는 중 오류가 발생했습니다."),
    CSV_WRITE_ERROR("E500006", HttpStatus.INTERNAL_SERVER_ERROR, "CSV 파일 작성 중 오류가 발생했습니다."),
    PARSE_ADDRESS_POINT_ERROR("E502003", HttpStatus.BAD_REQUEST, "주소 좌표 변환에 실패했습니다."),
    EXCEL_IO_ERROR("E500007", HttpStatus.INTERNAL_SERVER_ERROR,
        "엑셀 파일 접근 중 오류가 발생했습니다. 파일이 손상되었거나 접근할 수 없습니다.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
