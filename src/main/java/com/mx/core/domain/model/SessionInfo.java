package com.mx.core.domain.model;

/**
 * Value object que contiene información de la sesión del dispositivo.
 * Se usa para tracking de sesiones y seguridad.
 */
public record SessionInfo(
        String deviceId,
        String userAgent,
        String ipAddress
) {
    public static SessionInfo empty() {
        return new SessionInfo(null, null, null);
    }
}
