package com.windyc.community.user.exception;

import com.windyc.community.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {

    INVALID_EMAIL_TOKEN(HttpStatus.NOT_FOUND, "USER-404-01", "이메일 검증이 유효하지 않습니다."),
    INVALID_NICKNAME_TOKEN(HttpStatus.NOT_FOUND, "USER-404-02", "닉네임 검증이 유효하지 않습니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER-404-03", "사용자 정보를 찾을 수 없습니다."),

    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "USER-409-01", "중복되는 이메일입니다."),
    DUPLICATE_NICKNAME(HttpStatus.CONFLICT, "USER-409-02", "중복되는 닉네임입니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
