package com.mx.core.application.service.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mx.core.application.port.out.PasswordHasherPort;
import com.mx.core.application.port.out.RefreshTokenRepositoryPort;
import com.mx.core.application.port.out.UserRepositoryPort;
import com.mx.core.application.service.auth.jwt.JwtTokenProvider;
import com.mx.core.domain.model.RefreshToken;
import com.mx.core.domain.model.Role;
import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepositoryPort userRepo;
    @Mock
    private RefreshTokenRepositoryPort refreshTokenRepo;
    @Mock
    private PasswordHasherPort passwordHasher;
    @Mock
    private JwtTokenProvider jwtProvider;
    @Mock
    private com.mx.core.application.service.audit.AuditService auditService;
    @Mock
    private com.mx.core.infrastructure.observability.metrics.MetricsService metricsService;

    private Clock clock;
    private AuthService authService;

    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_PASSWORD = "password123";
    private static final String TEST_PASSWORD_HASH = "$2a$10$hashedpassword";
    private static final UUID TEST_USER_ID = UUID.randomUUID();
    private static final Instant FIXED_TIME = Instant.parse("2026-02-11T10:00:00Z");
    private static final String TEST_SECRET = "test-secret-key-must-be-at-least-256-bits-long-for-hs256-algorithm";

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(FIXED_TIME, ZoneId.systemDefault());
        authService = new AuthService(userRepo, refreshTokenRepo, passwordHasher, jwtProvider, auditService, metricsService, clock, 5);
    }

    @Test
    void login_Success() {
        // Given
        Role userRole = new Role(UUID.randomUUID(), "USER", "User role", Set.of("READ"));
        User user = new User(TEST_USER_ID, TEST_EMAIL, TEST_PASSWORD_HASH, "Test", "User",
                UserStatus.ACTIVE, new HashSet<>(List.of(userRole)), FIXED_TIME);

        String accessToken = "access-token";
        String refreshToken = "refresh-token";
        Instant expiration = FIXED_TIME.plusSeconds(1800);

        when(userRepo.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(user));
        when(passwordHasher.matches(TEST_PASSWORD, TEST_PASSWORD_HASH)).thenReturn(true);
        when(jwtProvider.generateAccessToken(eq(TEST_USER_ID), eq(TEST_EMAIL), anyList(), anyList())).thenReturn(accessToken);
        when(jwtProvider.generateRefreshToken(eq(TEST_USER_ID), anyString())).thenReturn(refreshToken);
        
        @SuppressWarnings("unchecked")
        Jws<Claims> mockJws = mock(Jws.class);
        Claims mockClaims = mock(Claims.class);
        when(mockJws.getPayload()).thenReturn(mockClaims);
        when(mockClaims.getExpiration()).thenReturn(Date.from(expiration));
        when(jwtProvider.parse(anyString())).thenReturn(mockJws);

        // When
        AuthTokens result = authService.login(TEST_EMAIL, TEST_PASSWORD, com.mx.core.domain.model.SessionInfo.empty());

        // Then
        assertThat(result).isNotNull();
        assertThat(result.accessToken()).isEqualTo(accessToken);
        assertThat(result.refreshToken()).isEqualTo(refreshToken);
        assertThat(result.tokenType()).isEqualTo("Bearer");

        verify(userRepo).findByEmail(TEST_EMAIL);
        verify(passwordHasher).matches(TEST_PASSWORD, TEST_PASSWORD_HASH);
        verify(jwtProvider).generateAccessToken(eq(TEST_USER_ID), eq(TEST_EMAIL), anyList(), anyList());
        verify(jwtProvider).generateRefreshToken(eq(TEST_USER_ID), anyString());
        verify(refreshTokenRepo).save(any(RefreshToken.class));
    }

    @Test
    void login_UserDisabled_ThrowsAuthException() {
        // Given
        Role userRole = new Role(UUID.randomUUID(), "USER", "User role", Set.of("READ"));
        User user = new User(TEST_USER_ID, TEST_EMAIL, TEST_PASSWORD_HASH, "Test", "User",
                UserStatus.DISABLED, new HashSet<>(List.of(userRole)), FIXED_TIME);

        when(userRepo.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(user));

        // When & Then
        assertThatThrownBy(() -> authService.login(TEST_EMAIL, TEST_PASSWORD, com.mx.core.domain.model.SessionInfo.empty()))
                .isInstanceOf(AuthException.class)
                .hasMessage("USER_DISABLED");

        verify(userRepo).findByEmail(TEST_EMAIL);
        verifyNoInteractions(passwordHasher, refreshTokenRepo);
    }

    @Test
    void login_InvalidPassword_ThrowsAuthException() {
        // Given
        Role userRole = new Role(UUID.randomUUID(), "USER", "User role", Set.of("READ"));
        User user = new User(TEST_USER_ID, TEST_EMAIL, TEST_PASSWORD_HASH, "Test", "User",
                UserStatus.ACTIVE, new HashSet<>(List.of(userRole)), FIXED_TIME);

        when(userRepo.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(user));
        when(passwordHasher.matches(TEST_PASSWORD, TEST_PASSWORD_HASH)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> authService.login(TEST_EMAIL, TEST_PASSWORD, com.mx.core.domain.model.SessionInfo.empty()))
                .isInstanceOf(AuthException.class)
                .hasMessage("INVALID_CREDENTIALS");

        verify(userRepo).findByEmail(TEST_EMAIL);
        verify(passwordHasher).matches(TEST_PASSWORD, TEST_PASSWORD_HASH);
        verifyNoInteractions(refreshTokenRepo);
    }

    @Test
    void logout_Success() {
        // Given
        String refreshToken = "refresh-token";
        String jti = UUID.randomUUID().toString();
        
        @SuppressWarnings("unchecked")
        Jws<Claims> mockJws = mock(Jws.class);
        Claims mockClaims = mock(Claims.class);
        when(mockJws.getPayload()).thenReturn(mockClaims);
        when(mockClaims.getId()).thenReturn(jti);
        when(mockClaims.getSubject()).thenReturn(TEST_USER_ID.toString());
        
        RefreshToken storedToken = new RefreshToken(UUID.randomUUID(), TEST_USER_ID, jti,
                "test-family", FIXED_TIME.plusSeconds(3600), FIXED_TIME, null,
                null, null, null, FIXED_TIME);

        when(jwtProvider.parse(refreshToken)).thenReturn(mockJws);
        when(jwtProvider.isRefreshToken(mockClaims)).thenReturn(true);
        when(refreshTokenRepo.findByJti(jti)).thenReturn(Optional.of(storedToken));

        // When
        authService.logout(refreshToken);

        // Then
        verify(jwtProvider).parse(refreshToken);
        verify(refreshTokenRepo).findByJti(jti);
        verify(refreshTokenRepo).save(any(RefreshToken.class));
    }

    @Test
    void logout_InvalidToken_DoesNothing() {
        // Given
        String refreshToken = "invalid-token";
        when(jwtProvider.parse(refreshToken)).thenThrow(new RuntimeException("Invalid token"));

        // When
        authService.logout(refreshToken);

        // Then
        verify(jwtProvider).parse(refreshToken);
        verifyNoInteractions(refreshTokenRepo);
    }

    @Test
    void refresh_TokenRotationWorks() {
        // Given: Valid refresh token
        String oldRefreshToken = "old-refresh-token";
        String jti = UUID.randomUUID().toString();
        
        Role userRole = new Role(UUID.randomUUID(), "USER", "User role", Set.of("READ"));
        User user = new User(TEST_USER_ID, TEST_EMAIL, TEST_PASSWORD_HASH, "Test", "User",
                UserStatus.ACTIVE, new HashSet<>(List.of(userRole)), FIXED_TIME);

        RefreshToken storedToken = new RefreshToken(UUID.randomUUID(), TEST_USER_ID, jti,
                "test-family", FIXED_TIME.plusSeconds(86400), FIXED_TIME, null,
                null, null, null, FIXED_TIME);

        @SuppressWarnings("unchecked")
        Jws<Claims> mockJws = mock(Jws.class);
        Claims mockClaims = mock(Claims.class);
        when(mockJws.getPayload()).thenReturn(mockClaims);
        when(mockClaims.getId()).thenReturn(jti);
        when(mockClaims.getSubject()).thenReturn(TEST_USER_ID.toString());

        when(jwtProvider.parse(anyString())).thenReturn(mockJws);
        when(jwtProvider.isRefreshToken(mockClaims)).thenReturn(true);
        when(refreshTokenRepo.findByJti(jti)).thenReturn(Optional.of(storedToken));
        when(userRepo.findById(TEST_USER_ID)).thenReturn(Optional.of(user));
        when(jwtProvider.generateAccessToken(eq(TEST_USER_ID), eq(TEST_EMAIL), anyList(), anyList())).thenReturn("new-access-token");
        when(jwtProvider.generateRefreshToken(eq(TEST_USER_ID), anyString())).thenReturn("new-refresh-token");
        when(mockClaims.getExpiration()).thenReturn(Date.from(FIXED_TIME.plusSeconds(86400)));

        // When
        AuthTokens result = authService.refresh(oldRefreshToken);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.accessToken()).isEqualTo("new-access-token");
        assertThat(result.refreshToken()).isEqualTo("new-refresh-token");
        verify(refreshTokenRepo, times(2)).save(any(RefreshToken.class));
    }

    @Test
    void refresh_ExpiredToken_ThrowsAuthException() {
        // Given
        String refreshToken = "expired-refresh-token";
        when(jwtProvider.parse(refreshToken)).thenThrow(io.jsonwebtoken.ExpiredJwtException.class);

        // When & Then
        assertThatThrownBy(() -> authService.refresh(refreshToken))
                .isInstanceOf(AuthException.class)
                .hasMessage("REFRESH_EXPIRED");
    }

    @Test
    void refresh_InvalidTokenType_ThrowsAuthException() {
        // Given
        String refreshToken = "access-token-not-refresh";
        
        @SuppressWarnings("unchecked")
        Jws<Claims> mockJws = mock(Jws.class);
        Claims mockClaims = mock(Claims.class);
        when(mockJws.getPayload()).thenReturn(mockClaims);

        when(jwtProvider.parse(refreshToken)).thenReturn(mockJws);
        when(jwtProvider.isRefreshToken(mockClaims)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> authService.refresh(refreshToken))
                .isInstanceOf(AuthException.class)
                .hasMessage("INVALID_TOKEN_TYPE");
    }

    @Test
    void refresh_TokenNotFoundInDatabase_ThrowsAuthException() {
        // Given
        String refreshToken = "unknown-refresh-token";
        String jti = UUID.randomUUID().toString();
        
        @SuppressWarnings("unchecked")
        Jws<Claims> mockJws = mock(Jws.class);
        Claims mockClaims = mock(Claims.class);
        when(mockJws.getPayload()).thenReturn(mockClaims);
        when(mockClaims.getId()).thenReturn(jti);
        when(mockClaims.getSubject()).thenReturn(TEST_USER_ID.toString());

        when(jwtProvider.parse(refreshToken)).thenReturn(mockJws);
        when(jwtProvider.isRefreshToken(mockClaims)).thenReturn(true);
        when(refreshTokenRepo.findByJti(jti)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> authService.refresh(refreshToken))
                .isInstanceOf(AuthException.class)
                .hasMessage("REFRESH_NOT_FOUND");
    }

    @Test
    void refresh_RevokedToken_ThrowsAuthException() {
        // Given
        String refreshToken = "revoked-refresh-token";
        String jti = UUID.randomUUID().toString();
        
        RefreshToken revokedToken = new RefreshToken(UUID.randomUUID(), TEST_USER_ID, jti,
                "test-family", FIXED_TIME.plusSeconds(86400), FIXED_TIME, FIXED_TIME.minusSeconds(100),
                null, null, null, FIXED_TIME);

        @SuppressWarnings("unchecked")
        Jws<Claims> mockJws = mock(Jws.class);
        Claims mockClaims = mock(Claims.class);
        when(mockJws.getPayload()).thenReturn(mockClaims);
        when(mockClaims.getId()).thenReturn(jti);
        when(mockClaims.getSubject()).thenReturn(TEST_USER_ID.toString());

        when(jwtProvider.parse(refreshToken)).thenReturn(mockJws);
        when(jwtProvider.isRefreshToken(mockClaims)).thenReturn(true);
        when(refreshTokenRepo.findByJti(jti)).thenReturn(Optional.of(revokedToken));

        // When & Then
        assertThatThrownBy(() -> authService.refresh(refreshToken))
                .isInstanceOf(AuthException.class)
                .hasMessage("REFRESH_REVOKED_OR_EXPIRED");
    }

    @Test
    void refresh_UserNotFound_ThrowsAuthException() {
        // Given
        String refreshToken = "valid-refresh-token";
        String jti = UUID.randomUUID().toString();
        
        RefreshToken storedToken = new RefreshToken(UUID.randomUUID(), TEST_USER_ID, jti,
                "test-family", FIXED_TIME.plusSeconds(86400), FIXED_TIME, null,
                null, null, null, FIXED_TIME);

        @SuppressWarnings("unchecked")
        Jws<Claims> mockJws = mock(Jws.class);
        Claims mockClaims = mock(Claims.class);
        when(mockJws.getPayload()).thenReturn(mockClaims);
        when(mockClaims.getId()).thenReturn(jti);
        when(mockClaims.getSubject()).thenReturn(TEST_USER_ID.toString());

        when(jwtProvider.parse(refreshToken)).thenReturn(mockJws);
        when(jwtProvider.isRefreshToken(mockClaims)).thenReturn(true);
        when(refreshTokenRepo.findByJti(jti)).thenReturn(Optional.of(storedToken));
        when(userRepo.findById(TEST_USER_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> authService.refresh(refreshToken))
                .isInstanceOf(AuthException.class)
                .hasMessage("USER_NOT_FOUND");
    }

    @Test
    void refresh_DisabledUser_ThrowsAuthException() {
        // Given
        String refreshToken = "valid-refresh-token";
        String jti = UUID.randomUUID().toString();
        
        Role userRole = new Role(UUID.randomUUID(), "USER", "User role", Set.of("READ"));
        User disabledUser = new User(TEST_USER_ID, TEST_EMAIL, TEST_PASSWORD_HASH, "Test", "User",
                UserStatus.DISABLED, new HashSet<>(List.of(userRole)), FIXED_TIME);

        RefreshToken storedToken = new RefreshToken(UUID.randomUUID(), TEST_USER_ID, jti,
                "test-family", FIXED_TIME.plusSeconds(86400), FIXED_TIME, null,
                null, null, null, FIXED_TIME);

        @SuppressWarnings("unchecked")
        Jws<Claims> mockJws = mock(Jws.class);
        Claims mockClaims = mock(Claims.class);
        when(mockJws.getPayload()).thenReturn(mockClaims);
        when(mockClaims.getId()).thenReturn(jti);
        when(mockClaims.getSubject()).thenReturn(TEST_USER_ID.toString());

        when(jwtProvider.parse(refreshToken)).thenReturn(mockJws);
        when(jwtProvider.isRefreshToken(mockClaims)).thenReturn(true);
        when(refreshTokenRepo.findByJti(jti)).thenReturn(Optional.of(storedToken));
        when(userRepo.findById(TEST_USER_ID)).thenReturn(Optional.of(disabledUser));

        // When & Then
        assertThatThrownBy(() -> authService.refresh(refreshToken))
                .isInstanceOf(AuthException.class)
                .hasMessage("USER_DISABLED");
    }
}
