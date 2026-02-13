package com.mx.core.infrastructure.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(
        String issuer,
        Integer accessTtlMin,
        Integer refreshTtlDays,
        Integer maxSessionsPerUser,
        String secret
) {}