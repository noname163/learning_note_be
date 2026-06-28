package com.learningnote.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(ServiceLoggingAspect.class);

    @Around("within(com.learningnote.service..*)")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long started = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            log.info("service_success method={} durationMs={}", method, System.currentTimeMillis() - started);
            return result;
        } catch (Throwable throwable) {
            log.warn("service_failure method={} durationMs={} error={}", method, System.currentTimeMillis() - started, throwable.toString());
            throw throwable;
        }
    }
}
