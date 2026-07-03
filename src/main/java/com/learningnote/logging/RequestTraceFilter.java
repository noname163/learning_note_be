package com.learningnote.logging;

import com.learningnote.api.dto.TraceHeaders;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestTraceFilter extends OncePerRequestFilter {
    private final StructuredLogWriter logs;

    public RequestTraceFilter(StructuredLogWriter logs) {
        this.logs = logs;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String requestId = headerOrUuid(request, TraceHeaders.REQUEST_ID_HEADER);
        String traceId = headerOrUuid(request, TraceHeaders.TRACE_ID_HEADER);
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        request.setAttribute(SystemLogContext.START_TIME_ATTR, System.currentTimeMillis());
        response.setHeader(TraceHeaders.REQUEST_ID_HEADER, requestId);
        response.setHeader(TraceHeaders.TRACE_ID_HEADER, traceId);
        MDC.put(TraceHeaders.REQUEST_ID_MDC, requestId);
        MDC.put(TraceHeaders.TRACE_ID_MDC, traceId);
        try {
            filterChain.doFilter(wrappedRequest, response);
        } finally {
            logs.request(wrappedRequest);
            MDC.clear();
        }
    }

    private String headerOrUuid(HttpServletRequest request, String header) {
        String value = request.getHeader(header);
        return value == null || value.isBlank() ? UUID.randomUUID().toString() : value;
    }
}
