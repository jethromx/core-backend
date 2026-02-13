package com.mx.core.infrastructure.observability.metrics;

import java.util.concurrent.TimeUnit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

/**
 * Aspect for automatically recording endpoint latency metrics.
 * Intercepts all REST controller methods and records their execution time.
 */
@Aspect
@Component
public class EndpointLatencyAspect {

    private final MeterRegistry meterRegistry;

    public EndpointLatencyAspect(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    /**
     * Around advice for REST controller methods.
     * Records execution time with endpoint and HTTP method tags.
     */
    @Around("execution(* com.mx.core.interfaces.rest.controller..*.*(..))")
    public Object recordEndpointLatency(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        try {
            Object result = joinPoint.proceed();
            recordMetric(className, methodName, startTime, "success");
            return result;
        } catch (Exception e) {
            recordMetric(className, methodName, startTime, "error");
            throw e;
        }
    }

    private void recordMetric(String controller, String method, long startTime, String status) {
        long duration = System.nanoTime() - startTime;
        
        Timer.builder("http.endpoint.latency")
                .description("Endpoint execution time")
                .tag("controller", controller)
                .tag("method", method)
                .tag("status", status)
                .register(meterRegistry)
                .record(duration, TimeUnit.NANOSECONDS);
    }
}
