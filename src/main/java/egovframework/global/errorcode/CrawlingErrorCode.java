package egovframework.global.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CrawlingErrorCode implements ErrorCode {

    CRAWLING_PARAMETER_INVALID("E400001", HttpStatus.BAD_REQUEST, "파라미터값(sh, lh)이 맞지 않습니다."),
    CRAWLING_SERVER_ERROR("E500001", HttpStatus.INTERNAL_SERVER_ERROR, "공공기관 서버 응답이 없거나 데이터를 처리할 수 없습니다.");


    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
