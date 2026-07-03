package com.learningnote.logging;

import com.learningnote.api.dto.ApiResponse;
import com.learningnote.api.dto.LoggableRequest;
import com.learningnote.api.dto.LoggableResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.HandlerMapping;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public final class ObjectIdExtractor {
    private static final List<String> PATH_ID_KEYS = List.of(
            "id", "noteId", "topicId", "questionId", "testId", "sessionId", "itemId", "tagId"
    );

    private ObjectIdExtractor() {
    }

    public static String fromRequest(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        Object explicit = request.getAttribute(SystemLogContext.OBJECT_ID_ATTR);
        if (explicit != null && !explicit.toString().isBlank()) {
            return explicit.toString();
        }
        Object variables = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (variables instanceof Map<?, ?> pathVariables) {
            for (String key : PATH_ID_KEYS) {
                Object value = pathVariables.get(key);
                if (value != null && !value.toString().isBlank()) {
                    return value.toString();
                }
            }
        }
        return null;
    }

    public static String fromArguments(Object[] args) {
        if (args == null) {
            return null;
        }
        for (Object arg : args) {
            String objectId = fromObject(arg);
            if (objectId != null) {
                return objectId;
            }
        }
        return null;
    }

    public static String fromObject(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LoggableRequest request) {
            return blankToNull(request.getObjectId());
        }
        if (value instanceof LoggableResponse response) {
            return blankToNull(response.getObjectId());
        }
        if (value instanceof ApiResponse<?> response) {
            return blankToNull(response.getObjectId());
        }
        Object id = invokeNoArg(value, "getId");
        if (id == null) {
            id = invokeNoArg(value, "id");
        }
        return id == null ? null : blankToNull(id.toString());
    }

    private static Object invokeNoArg(Object value, String methodName) {
        try {
            Method method = value.getClass().getMethod(methodName);
            return method.invoke(value);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
