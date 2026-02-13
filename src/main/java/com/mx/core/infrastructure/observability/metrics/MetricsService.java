package com.mx.core.infrastructure.observability.metrics;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;

/**
 * Service for recording custom application metrics.
 * Provides convenient methods for tracking business and security events.
 */
@Component
@RequiredArgsConstructor
public class MetricsService {

    private final MeterRegistry meterRegistry;

    /**
     * Record a failed login attempt.
     * @param reason Reason for failure (INVALID_CREDENTIALS, USER_DISABLED, etc.)
     */
    public void recordLoginFailed(String reason) {
        Counter.builder("auth.login.failed")
                .description("Number of failed login attempts")
                .tag("reason", reason)
                .register(meterRegistry)
                .increment();
    }

    /**
     * Record a successful login.
     */
    public void recordLoginSuccess() {
        Counter.builder("auth.login.success")
                .description("Number of successful logins")
                .register(meterRegistry)
                .increment();
    }

    /**
     * Record a logout event.
     */
    public void recordLogout() {
        Counter.builder("auth.logout")
                .description("Number of logout events")
                .register(meterRegistry)
                .increment();
    }

    /**
     * Record a token refresh.
     */
    public void recordTokenRefresh() {
        Counter.builder("auth.token.refresh")
                .description("Number of token refresh operations")
                .register(meterRegistry)
                .increment();
    }

    /**
     * Record a token reuse detection (security event).
     */
    public void recordTokenReuseDetected() {
        Counter.builder("security.token.reuse")
                .description("Number of token reuse attempts detected")
                .tag("severity", "critical")
                .register(meterRegistry)
                .increment();
    }

    /**
     * Record rate limit exceeded event.
     */
    public void recordRateLimitExceeded(String endpoint) {
        Counter.builder("security.ratelimit.exceeded")
                .description("Number of rate limit violations")
                .tag("endpoint", endpoint)
                .register(meterRegistry)
                .increment();
    }

    /**
     * Record an audit event.
     */
    public void recordAuditEvent(String eventType, boolean success) {
        Counter.builder("audit.events")
                .description("Number of audit events logged")
                .tag("type", eventType)
                .tag("success", String.valueOf(success))
                .register(meterRegistry)
                .increment();
    }

    /**
     * Time an operation and record its duration.
     * Usage:
     * <pre>
     * Timer.Sample sample = metricsService.startTimer();
     * try {
     *     // operation
     * } finally {
     *     metricsService.stopTimer(sample, "operation.name");
     * }
     * </pre>
     */
    public Timer.Sample startTimer() {
        return Timer.start(meterRegistry);
    }

    /**
     * Stop a timer and record the duration.
     */
    public void stopTimer(Timer.Sample sample, String timerName) {
        sample.stop(Timer.builder(timerName)
                .description("Duration of " + timerName)
                .register(meterRegistry));
    }

    /**
     * Record database query execution time.
     */
    public void recordDatabaseQuery(String queryType, long durationMs) {
        Timer.builder("database.query")
                .description("Database query execution time")
                .tag("type", queryType)
                .register(meterRegistry)
                .record(java.time.Duration.ofMillis(durationMs));
    }

    /**
     * Record active sessions count.
     */
    public void recordActiveSessions(int count) {
        meterRegistry.gauge("auth.sessions.active", count);
    }
}
