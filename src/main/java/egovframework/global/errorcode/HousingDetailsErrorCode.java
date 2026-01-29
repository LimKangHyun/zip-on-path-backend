package egovframework.global.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum HousingDetailsErrorCode implements ErrorCode {
    HOUSING_NOT_FOUND("E404006", HttpStatus.NOT_FOUND, "해당 호실 정보가 존재하지 않습니다.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}