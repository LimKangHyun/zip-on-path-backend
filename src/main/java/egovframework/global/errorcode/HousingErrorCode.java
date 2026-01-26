package egovframework.global.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.Required;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum HousingErrorCode implements ErrorCode {
    HOUSING_NOT_FOUND("E404001", HttpStatus.NOT_FOUND, "해당 주택 정보가 존재하지 않습니다.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
