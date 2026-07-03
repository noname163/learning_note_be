package com.learningnote.api.dto;

import org.slf4j.MDC;

public final class TraceHeaders {
    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String REQUEST_ID_MDC = "requestId";
    public static final String TRACE_ID_MDC = "traceId";
    public static final String USER_ID_MDC = "userId";

    private TraceHeaders() {
    }

    public static String requestId() {
        return MDC.get(REQUEST_ID_MDC);
    }

    public static String traceId() {
        return MDC.get(TRACE_ID_MDC);
    }

    public static String userId() {
        return MDC.get(USER_ID_MDC);
    }
}
