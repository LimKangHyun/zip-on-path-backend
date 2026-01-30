package egovframework.global.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum HousingTypeErrorCode implements ErrorCode {
    HOUSING_TYPE_NOT_FOUND("E404007", HttpStatus.NOT_FOUND, "해당 주택 정보가 존재하지 않습니다.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
