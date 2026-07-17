package com.learningnote.api.dto;

import java.time.Instant;

public class ApiResponse<T> implements LoggableResponse {
    private String status;
    private String messageCode;
    private String message;
    private T data;
    private String objectId;
    private String requestId;
    private String traceId;
    private Instant timestamp;

    public ApiResponse() {
    }

    public ApiResponse(String status, String messageCode, String message, T data, String objectId,
                       String requestId, String traceId, Instant timestamp) {
        this.status = status;
        this.messageCode = messageCode;
        this.message = message;
        this.data = data;
        this.objectId = objectId;
        this.requestId = requestId;
        this.traceId = traceId;
        this.timestamp = timestamp;
    }

    public static <T> ApiResponse<T> success(T data, String message, String objectId) {
        return new ApiResponse<>("SUCCESS", null, message, data, objectId,
                TraceHeaders.requestId(), TraceHeaders.traceId(), Instant.now());
    }

    public static <T> ApiResponse<T> error(String message, T data, String objectId) {
        return error(null, message, data, objectId);
    }

    public static <T> ApiResponse<T> error(String messageCode, String message, T data, String objectId) {
        return new ApiResponse<>("ERROR", messageCode, message, data, objectId,
                TraceHeaders.requestId(), TraceHeaders.traceId(), Instant.now());
    }

    @Override
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessageCode() {
        return messageCode;
    }

    public void setMessageCode(String messageCode) {
        this.messageCode = messageCode;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String getObjectId() {
        return objectId;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
