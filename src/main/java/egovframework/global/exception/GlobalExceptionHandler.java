package egovframework.global.exception;

import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ErrorCode;
import egovframework.global.errorcode.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 사용자 정의 에러 처리
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResponse> handleHousingException(CustomException e) {
        log.warn(e.getMessage());
        ErrorCode errorCode = e.getErrorCode();

        ErrorResponse response = new ErrorResponse(errorCode.getCode(), errorCode.getMessage());
        return new ResponseEntity<>(response, errorCode.getHttpStatus());
    }


    // 그 외 예상치 못한 서버 에러(500) 처리
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleCustomException(CustomException e) {
        log.warn(e.getMessage());
        ErrorCode errorCode = e.getErrorCode();

        ErrorResponse response = new ErrorResponse(errorCode.getCode(), errorCode.getMessage());
        return new ResponseEntity<>(response, errorCode.getHttpStatus());
    }
}
