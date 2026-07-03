package com.learningnote.logging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.learningnote.api.dto.TraceHeaders;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class StructuredLogWriter {
    private static final Logger SYSTEM_LOG = LoggerFactory.getLogger("SYSTEM_LOG");
    private static final Set<String> SENSITIVE_FIELDS = Set.of(
            "password", "oldpassword", "newpassword", "confirmpassword",
            "token", "accesstoken", "refreshtoken", "authorization", "cookie"
    );

    private final ObjectMapper objectMapper;
    private final AppLoggingProperties properties;

    public StructuredLogWriter(ObjectMapper objectMapper, AppLoggingProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    public void request(HttpServletRequest request) {
        if (!properties.isEnabled()) {
            return;
        }
        Map<String, Object> fields = base("REQUEST_LOG", "IN_PROGRESS", "Request received");
        fields.put("httpMethod", request.getMethod());
        fields.put("path", request.getRequestURI());
        fields.put("queryString", request.getQueryString());
        fields.put("clientIp", clientIp(request));
        fields.put("userAgent", request.getHeader("User-Agent"));
        fields.put("objectId", ObjectIdExtractor.fromRequest(request));
        fields.put("functionName", request.getAttribute(SystemLogContext.FUNCTION_NAME_ATTR));
        if (properties.isIncludeRequestBody()) {
            fields.put("requestBody", requestBody(request));
        }
        write(fields);
    }

    public void response(HttpServletRequest request, String functionName, String objectId,
                         long executionTimeMs, int httpStatus, Object responseBody) {
        if (!properties.isEnabled()) {
            return;
        }
        Map<String, Object> fields = base("RESPONSE_LOG", httpStatus >= 400 ? "FAILED" : "SUCCESS",
                httpStatus >= 400 ? "Request failed" : "Request completed");
        fields.put("objectId", firstNonBlank(objectId, ObjectIdExtractor.fromRequest(request), ObjectIdExtractor.fromObject(responseBody)));
        fields.put("functionName", firstNonBlank(functionName, request == null ? null : stringAttr(request, SystemLogContext.FUNCTION_NAME_ATTR)));
        fields.put("executionTimeMs", executionTimeMs);
        fields.put("httpStatus", httpStatus);
        if (properties.isIncludeResponseBody()) {
            fields.put("responseBody", maskAndLimit(responseBody));
        }
        write(fields);
    }

    public void error(HttpServletRequest request, String functionName, String objectId,
                      long executionTimeMs, Throwable throwable) {
        if (!properties.isEnabled()) {
            return;
        }
        Map<String, Object> fields = base("ERROR_LOG", "ERROR", "Request failed");
        fields.put("objectId", firstNonBlank(objectId, request == null ? null : ObjectIdExtractor.fromRequest(request)));
        fields.put("functionName", firstNonBlank(functionName, request == null ? null : stringAttr(request, SystemLogContext.FUNCTION_NAME_ATTR)));
        fields.put("executionTimeMs", executionTimeMs);
        fields.put("errorType", throwable.getClass().getName());
        fields.put("errorMessage", throwable.getMessage());
        fields.put("stackTrace", limit(stackTrace(throwable)));
        write(fields);
    }

    public boolean errorOnce(HttpServletRequest request, String functionName, String objectId,
                             long executionTimeMs, Throwable throwable) {
        if (request != null && Boolean.TRUE.equals(request.getAttribute(SystemLogContext.ERROR_LOGGED_ATTR))) {
            return false;
        }
        error(request, functionName, objectId, executionTimeMs, throwable);
        if (request != null) {
            request.setAttribute(SystemLogContext.ERROR_LOGGED_ATTR, true);
        }
        return true;
    }

    public Object maskAndLimit(Object value) {
        if (value == null) {
            return null;
        }
        try {
            JsonNode masked = mask(objectMapper.valueToTree(value));
            return limit(objectMapper.writeValueAsString(masked));
        } catch (IllegalArgumentException | JsonProcessingException exception) {
            return limit(String.valueOf(value));
        }
    }

    private Map<String, Object> base(String logType, String status, String message) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("logId", UUID.randomUUID().toString());
        fields.put("traceId", TraceHeaders.traceId());
        fields.put("requestId", TraceHeaders.requestId());
        fields.put("logType", logType);
        fields.put("timestamp", Instant.now().toString());
        fields.put("userId", TraceHeaders.userId());
        fields.put("objectId", null);
        fields.put("functionName", null);
        fields.put("executionTimeMs", null);
        fields.put("status", status);
        fields.put("message", message);
        return fields;
    }

    private void write(Map<String, Object> fields) {
        try {
            SYSTEM_LOG.info(objectMapper.writeValueAsString(fields));
        } catch (JsonProcessingException exception) {
            SYSTEM_LOG.warn("{\"logType\":\"ERROR_LOG\",\"status\":\"ERROR\",\"message\":\"Failed to serialize structured log\"}");
        }
    }

    private String requestBody(HttpServletRequest request) {
        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("multipart/")) {
            return null;
        }
        if (!(request instanceof ContentCachingRequestWrapper wrapper)) {
            return null;
        }
        byte[] body = wrapper.getContentAsByteArray();
        if (body.length == 0) {
            return null;
        }
        Charset charset = request.getCharacterEncoding() == null
                ? StandardCharsets.UTF_8
                : Charset.forName(request.getCharacterEncoding());
        return maskAndLimit(new String(body, charset)).toString();
    }

    private JsonNode mask(JsonNode node) {
        if (node == null || node.isNull()) {
            return node;
        }
        if (node.isObject()) {
            ObjectNode object = node.deepCopy();
            object.fieldNames().forEachRemaining(field -> {
                if (SENSITIVE_FIELDS.contains(normalize(field))) {
                    object.put(field, "***");
                } else {
                    object.set(field, mask(object.get(field)));
                }
            });
            return object;
        }
        if (node.isArray()) {
            ArrayNode array = objectMapper.createArrayNode();
            node.forEach(item -> array.add(mask(item)));
            return array;
        }
        if (node.isTextual()) {
            String text = node.asText();
            try {
                return mask(objectMapper.readTree(text));
            } catch (JsonProcessingException ignored) {
                return node;
            }
        }
        return node;
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String stackTrace(Throwable throwable) {
        StringWriter writer = new StringWriter();
        throwable.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }

    private String limit(String value) {
        if (value == null || properties.getMaxBodyLength() <= 0 || value.length() <= properties.getMaxBodyLength()) {
            return value;
        }
        return value.substring(0, properties.getMaxBodyLength()) + "...";
    }

    private String stringAttr(HttpServletRequest request, String name) {
        Object value = request.getAttribute(name);
        return value == null ? null : value.toString();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private String normalize(String field) {
        return field.replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
    }
}
