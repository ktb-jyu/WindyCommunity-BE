package com.windyc.community.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

import static com.windyc.community.common.exception.GlobalErrorCode.INVALID_ARGUMENT;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 개발자가 정의 및 발생시킨 예외
    @ExceptionHandler(BusinessException.class)
    protected ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e) {
        String code = e.getErrorCode().getCode();
        // 코드에 지정한 추가 정보가 있으면 e.message에 포함된다
        String message = e.getMessage();

        log.debug("BusinessException: {}: {}", code, message);
        return new ResponseEntity<>(new ErrorResponse(code, message), e.getErrorCode().getHttpStatus());
    }

    // 주로 DTO 필드에 선언한 유효성 검증 어노테이션에서 발생(@Valid 실패)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    protected ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException e) {
        ErrorCode errorCode = INVALID_ARGUMENT;
        String code = errorCode.getCode();
        String message = errorCode.getMessage();

        List<ValidationErrorResponse.FieldErrorDetail> errorDetails = e.getBindingResult().getFieldErrors()
                .stream()
                .map(error -> {
                    log.debug("ValidationException: {}: {}", error.getField(), error.getDefaultMessage());
                    return new ValidationErrorResponse.FieldErrorDetail(
                            error.getField(),
                            error.getDefaultMessage());
                }).toList();

        return new ResponseEntity<>(new ValidationErrorResponse(code, message, errorDetails), errorCode.getHttpStatus());
    }

    // 예상하지 못한 모든 예외
    @ExceptionHandler
    protected ResponseEntity<ErrorResponse> handleException(Exception e) {
        ErrorCode errorCode = GlobalErrorCode.from(e);
        String code = errorCode.getCode();
        String message = errorCode.getMessage();

        // 클라이언트에게는 예기치 못한 서버 내부 오류에 대해 상세히 알리지 않고, 로그에 남긴다
        log.error("GlobalException: {}: {}", code, e.getMessage());
        return new ResponseEntity<>(new ErrorResponse(code, message), errorCode.getHttpStatus());
    }
}
