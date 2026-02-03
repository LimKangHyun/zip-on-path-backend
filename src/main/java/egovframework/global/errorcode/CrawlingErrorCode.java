package egovframework.global.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CrawlingErrorCode implements ErrorCode {

    CRAWLING_PARAMETER_INVALID("E400001", HttpStatus.BAD_REQUEST, "파라미터값(sh, lh)이 맞지 않습니다."),
    CRAWLING_SERVER_ERROR("E502002", HttpStatus.INTERNAL_SERVER_ERROR, "공공기관 서버에서 응답을 받지 못했습니다."),
    CRAWLING_NO_EXCEL_LINK_FOUND("E500008", HttpStatus.INTERNAL_SERVER_ERROR, "엑셀 링크를 찾을 수 없습니다."),
    CRAWLING_MISSING_DATA("E500009", HttpStatus.INTERNAL_SERVER_ERROR, "공고의 HTML 태그를 찾을 수 없습니다."),
    CRAWLING_EXCEL_DOWNLOAD_FAILED("E502004", HttpStatus.INTERNAL_SERVER_ERROR, "Excel 다운로드에 실패했습니다.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
