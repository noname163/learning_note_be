package com.learningnote.api.dto;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiErrorResponse(
        String code,
        String message,
        Map<String, String> errors,
        String path,
        OffsetDateTime timestamp
) {
    public static ApiErrorResponse of(String code, String message, Map<String, String> errors, String path) {
        return new ApiErrorResponse(code, message, errors == null || errors.isEmpty() ? null : errors, path, OffsetDateTime.now());
    }
}
