package com.windyc.community.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    INVALID_FILE_NAME(HttpStatus.BAD_REQUEST, "FILE-400-01", "원본 파일명이 유효하지 않습니다."),
    MISSING_FILE_EXTENSION(HttpStatus.BAD_REQUEST, "FILE-400-02", "파일 확장자가 존재하지 않습니다."),
    UNSUPPORTED_IMAGE_FILE_EXTENSION(HttpStatus.BAD_REQUEST, "FILE-400-03", "지원하지 않는 이미지 파일 확장자입니다."),
    UNREADABLE_FILE_MIME_TYPE(HttpStatus.BAD_REQUEST, "FILE-400-04", "파일의 MIME 타입을 확인할 수 없습니다."),
    MIME_TYPE_MISMATCH(HttpStatus.BAD_REQUEST, "FILE-400-05", "파일의 MIME 타입이 확장자와 일치하지 않습니다."),

    FILE_NOT_FOUND_TO_DELETE(HttpStatus.NOT_FOUND, "FILE-404-01", "삭제할 파일을 찾을 수 없습니다.");


    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
