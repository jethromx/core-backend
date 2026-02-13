package com.mx.core.infrastructure.observability.metrics;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

class MetricsServiceTest {

    private MeterRegistry meterRegistry;
    private MetricsService metricsService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        metricsService = new MetricsService(meterRegistry);
    }

    @Test
    void recordLoginFailed_IncrementsCounter() {
        // When
        metricsService.recordLoginFailed("INVALID_CREDENTIALS");
        metricsService.recordLoginFailed("INVALID_CREDENTIALS");
        metricsService.recordLoginFailed("USER_DISABLED");

        // Then
        Counter counter = meterRegistry.find("auth.login.failed")
                .tag("reason", "INVALID_CREDENTIALS")
                .counter();
        assertThat(counter).isNotNull();
        assertThat(counter.count()).isEqualTo(2.0);

        Counter counterDisabled = meterRegistry.find("auth.login.failed")
                .tag("reason", "USER_DISABLED")
                .counter();
        assertThat(counterDisabled).isNotNull();
        assertThat(counterDisabled.count()).isEqualTo(1.0);
    }

    @Test
    void recordLoginSuccess_IncrementsCounter() {
        // When
        metricsService.recordLoginSuccess();
        metricsService.recordLoginSuccess();
        metricsService.recordLoginSuccess();

        // Then
        Counter counter = meterRegistry.find("auth.login.success").counter();
        assertThat(counter).isNotNull();
        assertThat(counter.count()).isEqualTo(3.0);
    }

    @Test
    void recordLogout_IncrementsCounter() {
        // When
        metricsService.recordLogout();

        // Then
        Counter counter = meterRegistry.find("auth.logout").counter();
        assertThat(counter).isNotNull();
        assertThat(counter.count()).isEqualTo(1.0);
    }

    @Test
    void recordTokenRefresh_IncrementsCounter() {
        // When
        metricsService.recordTokenRefresh();
        metricsService.recordTokenRefresh();

        // Then
        Counter counter = meterRegistry.find("auth.token.refresh").counter();
        assertThat(counter).isNotNull();
        assertThat(counter.count()).isEqualTo(2.0);
    }

    @Test
    void recordTokenReuseDetected_IncrementsCounterWithSeverityTag() {
        // When
        metricsService.recordTokenReuseDetected();

        // Then
        Counter counter = meterRegistry.find("security.token.reuse")
                .tag("severity", "critical")
                .counter();
        assertThat(counter).isNotNull();
        assertThat(counter.count()).isEqualTo(1.0);
    }

    @Test
    void recordRateLimitExceeded_IncrementsCounterWithEndpointTag() {
        // When
        metricsService.recordRateLimitExceeded("/api/v1/auth/login");
        metricsService.recordRateLimitExceeded("/api/v1/auth/login");
        metricsService.recordRateLimitExceeded("/api/v1/users");

        // Then
        Counter loginCounter = meterRegistry.find("security.ratelimit.exceeded")
                .tag("endpoint", "/api/v1/auth/login")
                .counter();
        assertThat(loginCounter).isNotNull();
        assertThat(loginCounter.count()).isEqualTo(2.0);

        Counter usersCounter = meterRegistry.find("security.ratelimit.exceeded")
                .tag("endpoint", "/api/v1/users")
                .counter();
        assertThat(usersCounter).isNotNull();
        assertThat(usersCounter.count()).isEqualTo(1.0);
    }

    @Test
    void recordAuditEvent_IncrementsCounter() {
        // When
        metricsService.recordAuditEvent("LOGIN_SUCCESS", true);
        metricsService.recordAuditEvent("LOGIN_FAILURE", false);

        // Then
        Counter successCounter = meterRegistry.find("audit.events")
                .tag("type", "LOGIN_SUCCESS")
                .tag("success", "true")
                .counter();
        assertThat(successCounter).isNotNull();
        assertThat(successCounter.count()).isEqualTo(1.0);

        Counter failureCounter = meterRegistry.find("audit.events")
                .tag("type", "LOGIN_FAILURE")
                .tag("success", "false")
                .counter();
        assertThat(failureCounter).isNotNull();
        assertThat(failureCounter.count()).isEqualTo(1.0);
    }

    @Test
    void multipleMetrics_TrackIndependently() {
        // When
        metricsService.recordLoginSuccess();
        metricsService.recordLoginFailed("INVALID_CREDENTIALS");
        metricsService.recordTokenRefresh();
        metricsService.recordLogout();

        // Then
        assertThat(meterRegistry.find("auth.login.success").counter().count()).isEqualTo(1.0);
        assertThat(meterRegistry.find("auth.login.failed").counter().count()).isEqualTo(1.0);
        assertThat(meterRegistry.find("auth.token.refresh").counter().count()).isEqualTo(1.0);
        assertThat(meterRegistry.find("auth.logout").counter().count()).isEqualTo(1.0);
    }

    @Test
    void recordDatabaseQuery_RecordsTimer() {
        // When
        metricsService.recordDatabaseQuery("SELECT", 50L);
        metricsService.recordDatabaseQuery("INSERT", 100L);

        // Then
        Timer selectTimer = meterRegistry.find("database.query")
                .tag("type", "SELECT")
                .timer();
        assertThat(selectTimer).isNotNull();
        assertThat(selectTimer.count()).isEqualTo(1);
    }

    @Test
    void allCounters_StartAtZero() {
        // When - No operations performed

        // Then - Counters should not exist yet
        assertThat(meterRegistry.find("auth.login.success").counter()).isNull();
        assertThat(meterRegistry.find("auth.logout").counter()).isNull();
    }

    @Test
    void sameMetric_DifferentTags_TrackedSeparately() {
        // When
        metricsService.recordLoginFailed("INVALID_CREDENTIALS");
        metricsService.recordLoginFailed("INVALID_CREDENTIALS");
        metricsService.recordLoginFailed("USER_DISABLED");
        metricsService.recordLoginFailed("ACCOUNT_LOCKED");

        // Then
        assertThat(meterRegistry.find("auth.login.failed")
                .tag("reason", "INVALID_CREDENTIALS")
                .counter().count()).isEqualTo(2.0);
        
        assertThat(meterRegistry.find("auth.login.failed")
                .tag("reason", "USER_DISABLED")
                .counter().count()).isEqualTo(1.0);
        
        assertThat(meterRegistry.find("auth.login.failed")
                .tag("reason", "ACCOUNT_LOCKED")
                .counter().count()).isEqualTo(1.0);
    }
}
