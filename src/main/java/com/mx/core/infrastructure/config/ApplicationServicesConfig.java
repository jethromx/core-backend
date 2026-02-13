package com.mx.core.infrastructure.config;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mx.core.application.port.in.AuthUseCase;
import com.mx.core.application.port.out.PasswordHasherPort;
import com.mx.core.application.port.out.RefreshTokenRepositoryPort;
import com.mx.core.application.port.out.UserRepositoryPort;
import com.mx.core.application.service.audit.AuditService;
import com.mx.core.application.service.auth.AuthService;
import com.mx.core.application.service.auth.jwt.JwtTokenProvider;
import com.mx.core.infrastructure.observability.metrics.MetricsService;
import com.mx.core.infrastructure.security.jwt.JwtProperties;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class ApplicationServicesConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public JwtTokenProvider jwtTokenProvider(JwtProperties props) {
        return new JwtTokenProvider(
                props
        );
    }

    @Bean
    public AuthUseCase authUseCase(UserRepositoryPort userRepo,
                                   RefreshTokenRepositoryPort refreshRepo,
                                   PasswordHasherPort hasher,
                                   JwtTokenProvider jwtProvider,
                                   AuditService auditService,
                                   MetricsService metricsService,
                                   Clock clock,
                                   JwtProperties props) {
        return new AuthService(userRepo, refreshRepo, hasher, jwtProvider, auditService, metricsService, clock, props.maxSessionsPerUser());
    }
}
