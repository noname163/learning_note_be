package com.learningnote.api;

import com.learningnote.api.dto.ApiResponse;
import com.learningnote.logging.ObjectIdExtractor;
import com.learningnote.logging.StructuredLogWriter;
import com.learningnote.logging.SystemLogContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.validation.FieldError;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    private final StructuredLogWriter logs;
    private final MessageSource messages;

    public ApiExceptionHandler(StructuredLogWriter logs, MessageSource messages) {
        this.logs = logs;
        this.messages = messages;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Object>> validation(MethodArgumentNotValidException exception, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Validation failed", errors, request, exception);
    }

    @ExceptionHandler(ConflictException.class)
    ResponseEntity<ApiResponse<Object>> conflict(ConflictException exception, HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "CONFLICT", exception.getMessage(), null, request, exception);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<ApiResponse<Object>> invalidCredentials(InvalidCredentialsException exception, HttpServletRequest request) {
        return response(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", exception.getMessage(), null, request, exception);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiResponse<Object>> notFound(ResourceNotFoundException exception, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, "NOT_FOUND", exception.getMessage(), null, request, exception);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiResponse<Object>> badRequest(IllegalArgumentException exception, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "BAD_REQUEST", exception.getMessage(), null, request, exception);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ApiResponse<Object>> invalidRequest(Exception exception, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Invalid request payload or query parameter", null, request, exception);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Object>> unexpected(Exception exception, HttpServletRequest request) {
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Internal server error", null, request, exception);
    }

    private ResponseEntity<ApiResponse<Object>> response(HttpStatus status, String code, String message,
                                                         Map<String, String> errors, HttpServletRequest request,
                                                         Throwable throwable) {
        String messageCode = messageCode(code, message);
        String localizedMessage = localizedMessage(messageCode, message, request.getLocale());
        Object data = errors == null || errors.isEmpty() ? null : Map.of("code", code, "errors", errors, "path", request.getRequestURI());
        long executionTimeMs = executionTimeMs(request);
        logs.errorOnce(request, functionName(request), ObjectIdExtractor.fromRequest(request), executionTimeMs, throwable);
        return ResponseEntity.status(status).body(ApiResponse.error(messageCode, localizedMessage, data, ObjectIdExtractor.fromRequest(request)));
    }

    private String messageCode(String code, String message) {
        if ("NOT_FOUND".equals(code) && "Template not found".equals(message)) return "templates.errors.notFound";
        if ("BAD_REQUEST".equals(code) && "Archived template cannot be default".equals(message)) return "templates.errors.archivedTemplateCannotBeDefault";
        if ("BAD_REQUEST".equals(code) && "Archived template cannot be applied".equals(message)) return "templates.errors.archivedTemplateCannotBeApplied";
        if ("BAD_REQUEST".equals(code) && "Archived template cannot be used".equals(message)) return "templates.errors.archivedTemplateCannotBeUsed";
        return "api.errors." + code.toLowerCase(Locale.ROOT).replace('_', '.');
    }

    private String localizedMessage(String messageCode, String fallback, Locale locale) {
        try {
            return messages.getMessage(messageCode, null, fallback, locale);
        } catch (NoSuchMessageException exception) {
            return fallback;
        }
    }

    private long executionTimeMs(HttpServletRequest request) {
        Object started = request.getAttribute(SystemLogContext.START_TIME_ATTR);
        return started instanceof Long start ? System.currentTimeMillis() - start : 0;
    }

    private String functionName(HttpServletRequest request) {
        Object functionName = request.getAttribute(SystemLogContext.FUNCTION_NAME_ATTR);
        return functionName == null ? null : functionName.toString();
    }
}
