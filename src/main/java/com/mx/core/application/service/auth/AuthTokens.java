package com.mx.core.application.service.auth;

public record AuthTokens(
        String accessToken,
        long accessTokenExpiresInSeconds,
        String refreshToken,
        long refreshTokenExpiresInSeconds,
        String tokenType // normalmente "Bearer"
) {}
