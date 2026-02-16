package com.mx.core.application.service.auth.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mx.core.infrastructure.security.jwt.JwtProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private static final String TEST_SECRET = "test-secret-key-must-be-at-least-256-bits-long-for-hs256-algorithm";
    private static final String TEST_ISSUER = "test-issuer";
    private static final int ACCESS_TTL_MIN = 15;
    private static final int REFRESH_TTL_DAYS = 30;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties(TEST_ISSUER, ACCESS_TTL_MIN, REFRESH_TTL_DAYS, 5, TEST_SECRET);
        jwtTokenProvider = new JwtTokenProvider(props);
    }

    @Test
    void generateAccessToken_Success() {
        // Given
        UUID userId = UUID.randomUUID();
        String email = "test@example.com";
        List<String> roles = List.of("USER", "ADMIN");

        // When
        String token = jwtTokenProvider.generateAccessToken(userId, email, roles, List.of("users.read", "roles.read"));

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        
        Jws<Claims> parsed = jwtTokenProvider.parse(token);
        Claims claims = parsed.getPayload();
        
        assertThat(claims.getSubject()).isEqualTo(userId.toString());
        assertThat(claims.get("email", String.class)).isEqualTo(email);
        assertThat(claims.get("roles", List.class)).containsExactlyElementsOf(roles);
        assertThat(claims.get("typ", String.class)).isEqualTo("access");
        assertThat(claims.getIssuer()).isEqualTo(TEST_ISSUER);
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isNotNull();
    }

    @Test
    void generateRefreshToken_Success() {
        // Given
        UUID userId = UUID.randomUUID();
        String jti = UUID.randomUUID().toString();

        // When
        String token = jwtTokenProvider.generateRefreshToken(userId, jti);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        
        Jws<Claims> parsed = jwtTokenProvider.parse(token);
        Claims claims = parsed.getPayload();
        
        assertThat(claims.getSubject()).isEqualTo(userId.toString());
        assertThat(claims.getId()).isEqualTo(jti);
        assertThat(claims.get("typ", String.class)).isEqualTo("refresh");
        assertThat(claims.getIssuer()).isEqualTo(TEST_ISSUER);
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isNotNull();
    }

    @Test
    void isAccessToken_ReturnsTrue_WhenTypeIsAccess() {
        // Given
        UUID userId = UUID.randomUUID();
        String token = jwtTokenProvider.generateAccessToken(userId, "test@example.com", List.of("USER"), List.of());
        Claims claims = jwtTokenProvider.parse(token).getPayload();

        // When
        boolean result = jwtTokenProvider.isAccessToken(claims);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void isRefreshToken_ReturnsTrue_WhenTypeIsRefresh() {
        // Given
        UUID userId = UUID.randomUUID();
        String jti = UUID.randomUUID().toString();
        String token = jwtTokenProvider.generateRefreshToken(userId, jti);
        Claims claims = jwtTokenProvider.parse(token).getPayload();

        // When
        boolean result = jwtTokenProvider.isRefreshToken(claims);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void isAccessToken_ReturnsFalse_WhenTypeIsRefresh() {
        // Given
        UUID userId = UUID.randomUUID();
        String jti = UUID.randomUUID().toString();
        String token = jwtTokenProvider.generateRefreshToken(userId, jti);
        Claims claims = jwtTokenProvider.parse(token).getPayload();

        // When
        boolean result = jwtTokenProvider.isAccessToken(claims);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void isRefreshToken_ReturnsFalse_WhenTypeIsAccess() {
        // Given
        UUID userId = UUID.randomUUID();
        String token = jwtTokenProvider.generateAccessToken(userId, "test@example.com", List.of("USER"), List.of());
        Claims claims = jwtTokenProvider.parse(token).getPayload();

        // When
        boolean result = jwtTokenProvider.isRefreshToken(claims);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void parse_ThrowsException_WhenTokenInvalid() {
        // Given
        String invalidToken = "invalid.token.here";

        // When & Then
        assertThatThrownBy(() -> jwtTokenProvider.parse(invalidToken))
                .isInstanceOf(Exception.class);
    }

    @Test
    void parse_ThrowsException_WhenIssuerMismatch() {
        // Given
        JwtProperties wrongIssuerProps = new JwtProperties("wrong-issuer", ACCESS_TTL_MIN, REFRESH_TTL_DAYS, 5, TEST_SECRET);
        JwtTokenProvider wrongProvider = new JwtTokenProvider(wrongIssuerProps);
        
        UUID userId = UUID.randomUUID();
        String token = wrongProvider.generateAccessToken(userId, "test@example.com", List.of("USER"), List.of());

        // When & Then
        assertThatThrownBy(() -> jwtTokenProvider.parse(token))
                .isInstanceOf(Exception.class);
    }
}
