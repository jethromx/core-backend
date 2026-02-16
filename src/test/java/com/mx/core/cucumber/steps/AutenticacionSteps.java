package com.mx.core.cucumber.steps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;

import com.mx.core.application.port.out.PasswordHasherPort;
import com.mx.core.application.port.out.RefreshTokenRepositoryPort;
import com.mx.core.application.port.out.UserRepositoryPort;
import com.mx.core.application.service.auth.AuthException;
import com.mx.core.application.service.auth.AuthService;
import com.mx.core.application.service.auth.AuthTokens;
import com.mx.core.application.service.auth.jwt.JwtTokenProvider;
import com.mx.core.domain.model.Role;
import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;

public class AutenticacionSteps {

    @Autowired
    private Clock clock;

    private UserRepositoryPort userRepo;
    private RefreshTokenRepositoryPort refreshTokenRepo;
    private PasswordHasherPort passwordHasher;
    private JwtTokenProvider jwtProvider;
    private com.mx.core.application.service.audit.AuditService auditService;
    private com.mx.core.infrastructure.observability.metrics.MetricsService metricsService;
    private AuthService authService;

    private User testUser;
    private AuthTokens result;
    private AuthException authException;

    public AutenticacionSteps() {
        userRepo = mock(UserRepositoryPort.class);
        refreshTokenRepo = mock(RefreshTokenRepositoryPort.class);
        passwordHasher = mock(PasswordHasherPort.class);
        jwtProvider = mock(JwtTokenProvider.class);
        auditService = mock(com.mx.core.application.service.audit.AuditService.class);
        metricsService = mock(com.mx.core.infrastructure.observability.metrics.MetricsService.class);
        clock = Clock.systemDefaultZone();
        authService = new AuthService(userRepo, refreshTokenRepo, passwordHasher, jwtProvider, auditService, metricsService, clock, 5);
    }

    @Dado("que existe un usuario con email {string} y contraseña {string}")
    public void queExisteUnUsuarioConEmailYContraseña(String email, String password) {
        Role userRole = new Role(UUID.randomUUID(), "USER", "User role", Set.of("READ"));
        testUser = new User(
                UUID.randomUUID(),
                email,
                "$2a$10$hashedpassword",
                "Test",
                "User",
                UserStatus.ACTIVE,
                new HashSet<>(Set.of(userRole)),
                Instant.now()
        );

        when(userRepo.findByEmail(email)).thenReturn(Optional.of(testUser));
        when(passwordHasher.matches(password, testUser.getPasswordHash())).thenReturn(true);
        when(passwordHasher.matches(argThat(p -> !p.equals(password)), anyString())).thenReturn(false);
        
        // Mock JWT generation
        when(jwtProvider.generateAccessToken(any(), anyString(), any(), any())).thenReturn("access-token");
        when(jwtProvider.generateRefreshToken(any(), anyString())).thenReturn("refresh-token");
        when(jwtProvider.parse(anyString())).thenReturn(mock(io.jsonwebtoken.Jws.class));
        when(jwtProvider.parse(anyString()).getPayload()).thenReturn(mock(io.jsonwebtoken.Claims.class));
        when(jwtProvider.parse(anyString()).getPayload().getExpiration())
                .thenReturn(java.util.Date.from(Instant.now().plusSeconds(1800)));
    }

    @Dado("que existe un usuario deshabilitado con email {string} y contraseña {string}")
    public void queExisteUnUsuarioDeshabilitadoConEmailYContraseña(String email, String password) {
        Role userRole = new Role(UUID.randomUUID(), "USER", "User role", Set.of("READ"));
        testUser = new User(
                UUID.randomUUID(),
                email,
                "$2a$10$hashedpassword",
                "Test",
                "User",
                UserStatus.DISABLED,
                new HashSet<>(Set.of(userRole)),
                Instant.now()
        );

        when(userRepo.findByEmail(email)).thenReturn(Optional.of(testUser));
        when(passwordHasher.matches(password, testUser.getPasswordHash())).thenReturn(true);
    }

    @Cuando("el usuario intenta hacer login con email {string} y contraseña {string}")
    public void elUsuarioIntentaHacerLoginConEmailYContraseña(String email, String password) {
        // Si el usuario no fue configurado previamente, simular que no existe
        if (testUser == null || !testUser.getEmail().equals(email)) {
            when(userRepo.findByEmail(email)).thenReturn(Optional.empty());
        }
        
        try {
            result = authService.login(email, password, com.mx.core.domain.model.SessionInfo.empty());
        } catch (AuthException e) {
            authException = e;
        }
    }

    @Entonces("el login es exitoso")
    public void elLoginEsExitoso() {
        assertThat(result).isNotNull();
        assertThat(authException).isNull();
    }

    @Y("se devuelven tokens de acceso y refresh")
    public void seDevuelvenTokensDeAccesoYRefresh() {
        assertThat(result.accessToken()).isNotNull();
        assertThat(result.refreshToken()).isNotNull();
        assertThat(result.tokenType()).isEqualTo("Bearer");
    }

    @Entonces("el login falla con error {string}")
    public void elLoginFallaConError(String errorCode) {
        assertThat(authException).isNotNull();
        assertThat(authException.getMessage()).isEqualTo(errorCode);
    }
}
