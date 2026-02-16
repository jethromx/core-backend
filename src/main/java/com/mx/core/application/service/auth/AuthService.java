package com.mx.core.application.service.auth;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mx.core.application.port.in.AuthUseCase;
import com.mx.core.application.port.out.PasswordHasherPort;
import com.mx.core.application.port.out.RefreshTokenRepositoryPort;
import com.mx.core.application.port.out.UserRepositoryPort;
import com.mx.core.application.service.audit.AuditService;
import com.mx.core.application.service.auth.jwt.JwtTokenProvider;
import com.mx.core.domain.model.RefreshToken;
import com.mx.core.domain.model.SessionInfo;
import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;
import com.mx.core.infrastructure.observability.metrics.MetricsService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;

/**
 * Servicio de autenticación que implementa los casos de uso de login, refresh y logout.
 * 
 * <p>Este servicio es el núcleo de la autenticación del sistema, manejando:
 * <ul>
 *   <li>Login con email y contraseña</li>
 *   <li>Generación de access y refresh tokens (JWT)</li>
 *   <li>Renovación de tokens mediante refresh token</li>
 *   <li>Logout revocando refresh tokens</li>
 * </ul>
 * 
 * <p><b>Arquitectura Hexagonal:</b> Esta clase pertenece a la capa de aplicación y NO tiene
 * dependencias de frameworks específicos (Spring, etc). Solo depende de puertos (interfaces)
 * que son implementados por adaptadores en la capa de infraestructura.
 * 
 * <p><b>Seguridad:</b>
 * <ul>
 *   <li>Las contraseñas se verifican usando BCrypt a través del puerto PasswordHasherPort</li>
 *   <li>Los tokens se generan con firma HMAC-SHA256</li>
 *   <li>Los refresh tokens se almacenan en BD para permitir revocación</li>
 *   <li>Se valida el estado del usuario (debe estar ACTIVE)</li>
 * </ul>
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 * @see AuthUseCase
 * @see JwtTokenProvider
 */
public class AuthService implements AuthUseCase {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepositoryPort userRepo;
    private final RefreshTokenRepositoryPort refreshTokenRepo;
    private final PasswordHasherPort passwordHasher;
    private final JwtTokenProvider jwtProvider;
    private final AuditService auditService;
    private final MetricsService metricsService;
    private final Clock clock;
    private final int maxSessionsPerUser;

    public AuthService(UserRepositoryPort userRepo,
                       RefreshTokenRepositoryPort refreshTokenRepo,
                       PasswordHasherPort passwordHasher,
                       JwtTokenProvider jwtProvider,
                       AuditService auditService,
                       MetricsService metricsService,
                       Clock clock,
                       int maxSessionsPerUser) {
        this.userRepo = userRepo;
        this.refreshTokenRepo = refreshTokenRepo;
        this.passwordHasher = passwordHasher;
        this.jwtProvider = jwtProvider;
        this.auditService = auditService;
        this.metricsService = metricsService;
        this.clock = clock;
        this.maxSessionsPerUser = maxSessionsPerUser;
    }

    /**
     * Autentica a un usuario con email y contraseña, generando tokens JWT.
     * 
     * <p>Proceso de autenticación:
     * <ol>
     *   <li>Busca el usuario por email</li>
     *   <li>Valida que el usuario exista y esté activo</li>
     *   <li>Verifica la contraseña con BCrypt</li>
     *   <li>Genera un access token con roles del usuario</li>
     *   <li>Genera un refresh token y lo almacena en BD</li>
     * </ol>
     * 
     * @param email Email del usuario (debe existir en el sistema)
     * @param password Contraseña en texto plano (se verifica contra el hash)
     * @return {@link AuthTokens} conteniendo accessToken, refreshToken y expiresIn
     * @throws AuthException si las credenciales son inválidas o el usuario está deshabilitado
     *         con códigos:
     *         <ul>
     *           <li>INVALID_CREDENTIALS: Email no existe o contraseña incorrecta</li>
     *           <li>USER_DISABLED: Usuario existe pero está deshabilitado</li>
     *         </ul>
     */
    @Override
    public AuthTokens login(String email, String password, SessionInfo sessionInfo) {
        log.debug("Login attempt for user: {}", email);
        
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Login failed: User not found - {}", email);
                    auditService.logLoginFailed(email, sessionInfo.ipAddress(), 
                            sessionInfo.userAgent(), "USER_NOT_FOUND");
                    metricsService.recordLoginFailed("USER_NOT_FOUND");
                    return new AuthException("INVALID_CREDENTIALS");
                });

        log.debug("User found: {}, status: {}, roles: {}", email, user.getStatus(), user.getRoles().size());

        if (user.getStatus() != UserStatus.ACTIVE) {
            log.warn("Login failed: User disabled - {}", email);
            auditService.logLoginFailed(email, sessionInfo.ipAddress(), 
                    sessionInfo.userAgent(), "USER_DISABLED");
            metricsService.recordLoginFailed("USER_DISABLED");
            throw new AuthException("USER_DISABLED");
        }

        if (!passwordHasher.matches(password, user.getPasswordHash())) {
            log.warn("Login failed: Invalid credentials - {}", email);
            auditService.logLoginFailed(email, sessionInfo.ipAddress(), 
                    sessionInfo.userAgent(), "INVALID_PASSWORD");
            metricsService.recordLoginFailed("INVALID_PASSWORD");
            throw new AuthException("INVALID_CREDENTIALS");
        }

        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName())
                .toList();

        List<String> permissions = user.getRoles().stream()
                .flatMap(r -> r.getPermissionKeys().stream())
                .distinct()
                .toList();

        Instant now = Instant.now(clock);
        
        // Enforce session limit: revoke oldest tokens if limit exceeded
        enforceSessionLimit(user.getId(), now);
        
        String access = jwtProvider.generateAccessToken(user.getId(), user.getEmail(), roles, permissions);

        String tokenFamily = UUID.randomUUID().toString();
        String jti = UUID.randomUUID().toString();
        String refresh = jwtProvider.generateRefreshToken(user.getId(), jti);

        // Parseamos el refresh para sacar expiración
        Jws<Claims> parsed = jwtProvider.parse(refresh);
        Instant exp = parsed.getPayload().getExpiration().toInstant();

        RefreshToken rt = new RefreshToken(
                null, // El ID será generado por la base de datos
                user.getId(),
                jti,
                tokenFamily,
                exp,
                now,
                null,
                sessionInfo.deviceId(),
                sessionInfo.userAgent(),
                sessionInfo.ipAddress(),
                now // lastUsedAt = createdAt initially
        );
        
        // Log audit event for successful login
        auditService.logLoginSuccess(user.getId(), email, sessionInfo.ipAddress(), 
                sessionInfo.userAgent());
        metricsService.recordLoginSuccess();
        
        refreshTokenRepo.save(rt);

        long accessTtlSec = parsedAccessTtlSeconds(access); // placeholder, ver nota abajo
        long refreshTtlSec = exp.getEpochSecond() - now.getEpochSecond();

        log.info("Login successful for user: {} (ID: {})", email, user.getId());
        return new AuthTokens(access, accessTtlSec, refresh, refreshTtlSec, "Bearer");
    }

    @Override
    public AuthTokens refresh(String refreshToken) {
        log.debug("Token refresh attempt");
        Instant now = Instant.now(clock);

        Claims claims;
        try {
            claims = jwtProvider.parse(refreshToken).getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("Token refresh failed: Refresh token expired");
            throw new AuthException("REFRESH_EXPIRED");
        }

        if (!jwtProvider.isRefreshToken(claims)) {
            log.warn("Token refresh failed: Invalid token type");
            throw new AuthException("INVALID_TOKEN_TYPE");
        }

        String jti = claims.getId();
        UUID userId = UUID.fromString(claims.getSubject());
        log.debug("Refreshing token for user ID: {} with JTI: {}", userId, jti);

        RefreshToken stored = refreshTokenRepo.findByJti(jti)
                .orElseThrow(() -> {
                    log.warn("Token refresh failed: Refresh token not found in database - JTI: {}", jti);
                    return new AuthException("REFRESH_NOT_FOUND");
                });

        if (!stored.isActive(now)) {
            // REUSE DETECTION: Check if token was already rotated
            List<RefreshToken> familyTokens = refreshTokenRepo.findByTokenFamily(stored.getTokenFamily());
            boolean wasRotated = familyTokens.stream()
                    .anyMatch(t -> !t.getJti().equals(jti) && t.getCreatedAt().isAfter(stored.getCreatedAt()));
            
            if (wasRotated) {
                // Token reuse detected! Revoke entire family (possible token theft)
                log.error("SECURITY: Token reuse detected! Revoking entire token family - JTI: {}, Family: {}", 
                        jti, stored.getTokenFamily());
                metricsService.recordTokenReuseDetected();
                refreshTokenRepo.revokeAllByTokenFamily(stored.getTokenFamily(), now);
                throw new AuthException("TOKEN_REUSE_DETECTED");
            }
            
            log.warn("Token refresh failed: Token revoked or expired - JTI: {}", jti);
            throw new AuthException("REFRESH_REVOKED_OR_EXPIRED");
        }

        // Aquí puedes también comprobar que el usuario siga activo
        User user = userRepo.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Token refresh failed: User not found - ID: {}", userId);
                    return new AuthException("USER_NOT_FOUND");
                });
        if (user.getStatus() != UserStatus.ACTIVE) {
            log.warn("Token refresh failed: User disabled - {}", user.getEmail());
            throw new AuthException("USER_DISABLED");
        }

        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName())
                .toList();

        List<String> permissions = user.getRoles().stream()
                .flatMap(r -> r.getPermissionKeys().stream())
                .distinct()
                .toList();

        // ROTACIÓN: revocamos el viejo y generamos uno nuevo en la misma familia
        String newAccess = jwtProvider.generateAccessToken(user.getId(), user.getEmail(), roles, permissions);
        String newJti = UUID.randomUUID().toString();
        String newRefresh = jwtProvider.generateRefreshToken(user.getId(), newJti);

        Claims newRefreshClaims = jwtProvider.parse(newRefresh).getPayload();
        Instant newExp = newRefreshClaims.getExpiration().toInstant();

        // Use the rotate() method to create new token in same family
        RefreshToken newRt = stored.rotate(newJti, newExp, now);
        
        // Update last used timestamp on old token before revoking
        RefreshToken updatedStored = stored.updateLastUsed(now);
        
        // Revoke old token
        refreshTokenRepo.save(updatedStored.revoke(now));
        
        // Save new token
        refreshTokenRepo.save(newRt);

        long accessTtlSec = parsedAccessTtlSeconds(newAccess); // ver nota
        long refreshTtlSec = newExp.getEpochSecond() - now.getEpochSecond();

        log.info("Token refresh successful for user: {} (ID: {})", user.getEmail(), userId);
        metricsService.recordTokenRefresh();
        return new AuthTokens(newAccess, accessTtlSec, newRefresh, refreshTtlSec, "Bearer");
    }

    @Override
    public void logout(String refreshToken) {
        log.debug("Logout attempt");
        Instant now = Instant.now(clock);

        Claims claims;
        try {
            claims = jwtProvider.parse(refreshToken).getPayload();
        } catch (Exception e) {
            log.debug("Logout: Invalid token provided, ignoring (idempotent)");
            // token inválido => opcionalmente ignorar (idempotente)
            return;
        }

        if (!jwtProvider.isRefreshToken(claims)) {
            log.debug("Logout: Not a refresh token, ignoring");
            return;
        }

        String jti = claims.getId();
        UUID userId = UUID.fromString(claims.getSubject());
        log.debug("Logout for user ID: {} with JTI: {}", userId, jti);

        refreshTokenRepo.findByJti(jti)
                .filter(rt -> rt.isActive(now))
                .ifPresent(rt -> {
                    refreshTokenRepo.save(rt.revoke(now));
                    log.info("Logout successful for user ID: {}", userId);
                    metricsService.recordLogout();
                    
                    // Log audit event
                    User user = userRepo.findById(userId).orElse(null);
                    String username = user != null ? user.getEmail() : null;
                    auditService.logLogout(userId, username, null);
                });
    }

    @Override
    public void logoutAll(UUID userId) {
        log.debug("Logout all sessions for user ID: {}", userId);
        Instant now = Instant.now(clock);
        
        int revokedCount = refreshTokenRepo.revokeAllByUser(userId, now);
        log.info("Logout all successful: Revoked {} sessions for user ID: {}", revokedCount, userId);
    }

    @Override
    public List<RefreshToken> getActiveSessions(UUID userId) {
        log.debug("Fetching active sessions for user ID: {}", userId);
        Instant now = Instant.now(clock);
        return refreshTokenRepo.findActiveTokensByUser(userId, now);
    }

    @Override
    public void revokeSession(UUID userId, UUID sessionId) {
        log.debug("Revoking session {} for user ID: {}", sessionId, userId);
        Instant now = Instant.now(clock);
        
        RefreshToken token = refreshTokenRepo.findById(sessionId)
                .orElseThrow(() -> {
                    log.warn("Session not found: {}", sessionId);
                    return new AuthException("SESSION_NOT_FOUND");
                });
        
        // Verify the token belongs to the user (security check)
        if (!token.getUserId().equals(userId)) {
            log.warn("Security violation: User {} attempted to revoke session {} owned by user {}", 
                    userId, sessionId, token.getUserId());
            throw new AuthException("SESSION_NOT_OWNED");
        }
        
        if (token.isActive(now)) {
            refreshTokenRepo.save(token.revoke(now));
            log.info("Session {} revoked for user ID: {}", sessionId, userId);
        } else {
            log.debug("Session {} already inactive", sessionId);
        }
    }

    /**
     * Enforces the maximum session limit per user by revoking the oldest tokens.
     * This prevents unlimited session accumulation.
     */
    private void enforceSessionLimit(UUID userId, Instant now) {
        long activeCount = refreshTokenRepo.countActiveTokensByUser(userId, now);
        
        if (activeCount >= maxSessionsPerUser) {
            List<RefreshToken> activeSessions = refreshTokenRepo.findActiveTokensByUser(userId, now);
            
            // Sort by creation date and revoke oldest tokens
            int toRevoke = (int) (activeCount - maxSessionsPerUser + 1);
            activeSessions.stream()
                    .sorted((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                    .limit(toRevoke)
                    .forEach(token -> {
                        refreshTokenRepo.save(token.revoke(now));
                        log.debug("Session limit enforced: Revoked token JTI: {} for user: {}", 
                                token.getJti(), userId);
                    });
            
            log.info("Session limit enforced: Revoked {} old sessions for user ID: {}", toRevoke, userId);
        }
    }

    private long parsedAccessTtlSeconds(String accessToken) {
        Claims c = jwtProvider.parse(accessToken).getPayload();
        Instant now = Instant.now(clock);
        return c.getExpiration().toInstant().getEpochSecond() - now.getEpochSecond();
    }
}

