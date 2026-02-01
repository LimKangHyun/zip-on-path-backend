package egovframework.global.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum FacilityErrorCode implements ErrorCode {

    FILE_NOT_FOUND("E500001", HttpStatus.INTERNAL_SERVER_ERROR, "파일 경로가 맞지 않습니다."),
    FACILITY_SERVER_ERROR("E500002", HttpStatus.INTERNAL_SERVER_ERROR, "주변시설 데이터 처리 중 오류가 발생했습니다.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
