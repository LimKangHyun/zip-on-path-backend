package egovframework.global.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum GeOnPaaSErrorCode implements ErrorCode {

    API_SERVER_ERROR("E502001", HttpStatus.BAD_GATEWAY, "주소 검색 중 오류가 발생했습니다."),
    ADDRESS_NOT_FOUND("E404001", HttpStatus.NOT_FOUND, "검색 결과가 없습니다.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
