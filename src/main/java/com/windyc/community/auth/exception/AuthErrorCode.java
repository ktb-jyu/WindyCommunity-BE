package com.windyc.community.auth.exception;

import com.windyc.community.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AuthErrorCode implements ErrorCode {

    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "AUTH-401-01", "로그인 후 이용 가능합니다."),
    EXPIRED_AUTHENTICATION(HttpStatus.UNAUTHORIZED, "AUTH-401-02", "만료된 인증 정보입니다."),
    FAILED_AUTHENTICATION(HttpStatus.UNAUTHORIZED, "AUTH-401-03", "회원 인증에 실패했습니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
