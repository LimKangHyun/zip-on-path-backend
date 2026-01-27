package egovframework.global.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CrawlingErrorCode implements ErrorCode {

    CRAWLING_PARAMETER_INVALID("E400001", HttpStatus.BAD_REQUEST, "파라미터값(sh, lh)이 맞지 않습니다.");


    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
