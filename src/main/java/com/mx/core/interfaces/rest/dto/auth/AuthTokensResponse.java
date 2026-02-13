package com.mx.core.interfaces.rest.dto.auth;

public record AuthTokensResponse(
        String accessToken,
        long accessTokenExpiresInSeconds,
        String refreshToken,
        long refreshTokenExpiresInSeconds,
        String tokenType
) {}
