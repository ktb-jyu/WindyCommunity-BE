package com.windyc.community.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
public class ValidationErrorResponse extends ErrorResponse {
    private final List<FieldErrorDetail> fieldErrors;

    public ValidationErrorResponse(String code, String message, List<FieldErrorDetail> fieldErrors) {
        super(code, message);
        this.fieldErrors = fieldErrors;
    }

    @Getter
    @AllArgsConstructor
    public static class FieldErrorDetail {
        private String field;
        private String message;
    }
}
