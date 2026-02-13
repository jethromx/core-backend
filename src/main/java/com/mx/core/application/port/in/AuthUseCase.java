package com.mx.core.application.port.in;

import java.util.List;
import java.util.UUID;

import com.mx.core.application.service.auth.AuthTokens;
import com.mx.core.domain.model.RefreshToken;
import com.mx.core.domain.model.SessionInfo;

public interface AuthUseCase {
    /**
     * Autentica al usuario con email + password
     * y devuelve access + refresh tokens.
     */
    AuthTokens login(String email, String password, SessionInfo sessionInfo);

    /**
     * Genera un nuevo par de tokens a partir de un refresh token válido.
     */
    AuthTokens refresh(String refreshToken);

    /**
     * Invalida el refresh token (logout) según la estrategia elegida.
     *  - Si usas estado (BD): marca el token/jti como revocado.
     *  - Si eres 100% stateless: puede ser un no-op o lanzar UnsupportedOperation.
     */
    void logout(String refreshToken);

    /**
     * Revoca todas las sesiones activas de un usuario (logout all).
     * Útil para casos como: cambio de contraseña, dispositivo perdido, etc.
     */
    void logoutAll(UUID userId);

    /**
     * Lista todas las sesiones activas del usuario.
     */
    List<RefreshToken> getActiveSessions(UUID userId);

    /**
     * Revoca una sesión específica por su ID.
     */
    void revokeSession(UUID userId, UUID sessionId);
}
