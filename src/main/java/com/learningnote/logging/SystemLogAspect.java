package com.learningnote.logging;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Aspect
@Component
public class SystemLogAspect {
    private final StructuredLogWriter logs;

    public SystemLogAspect(StructuredLogWriter logs) {
        this.logs = logs;
    }

    @Around("@annotation(com.learningnote.logging.SystemLog) || @within(org.springframework.web.bind.annotation.RestController)")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        SystemLog systemLog = AnnotationUtils.findAnnotation(method, SystemLog.class);
        String functionName = functionName(systemLog, method);
        HttpServletRequest request = currentRequest();
        String objectId = firstNonBlank(systemLog == null ? null : systemLog.objectId(),
                ObjectIdExtractor.fromArguments(joinPoint.getArgs()),
                request == null ? null : ObjectIdExtractor.fromRequest(request));
        if (request != null) {
            request.setAttribute(SystemLogContext.FUNCTION_NAME_ATTR, functionName);
            if (objectId != null) {
                request.setAttribute(SystemLogContext.OBJECT_ID_ATTR, objectId);
            }
        }

        long started = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - started;
            logs.response(request, functionName, firstNonBlank(objectId, ObjectIdExtractor.fromObject(responseBody(result))),
                    duration, httpStatus(result, method), responseBody(result));
            return result;
        } catch (Throwable throwable) {
            long duration = System.currentTimeMillis() - started;
            logs.errorOnce(request, functionName, objectId, duration, throwable);
            throw throwable;
        }
    }

    private String functionName(SystemLog systemLog, Method method) {
        if (systemLog != null && !systemLog.functionName().isBlank()) {
            return systemLog.functionName();
        }
        return method.getDeclaringClass().getSimpleName() + "." + method.getName();
    }

    private Object responseBody(Object result) {
        return result instanceof ResponseEntity<?> response ? response.getBody() : result;
    }

    private int httpStatus(Object result, Method method) {
        if (result instanceof ResponseEntity<?> response) {
            return response.getStatusCode().value();
        }
        ResponseStatus responseStatus = AnnotationUtils.findAnnotation(method, ResponseStatus.class);
        if (responseStatus != null) {
            HttpStatus status = responseStatus.code() == HttpStatus.INTERNAL_SERVER_ERROR
                    ? responseStatus.value()
                    : responseStatus.code();
            return status.value();
        }
        return HttpStatus.OK.value();
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
