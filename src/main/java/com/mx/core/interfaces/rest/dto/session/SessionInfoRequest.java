package com.mx.core.interfaces.rest.dto.session;

import jakarta.validation.constraints.Size;

/**
 * Request para crear una sesión con información del dispositivo.
 */
public record SessionInfoRequest(
        @Size(max = 255, message = "Device ID must not exceed 255 characters")
        String deviceId,
        
        @Size(max = 500, message = "User-Agent must not exceed 500 characters")
        String userAgent,
        
        @Size(max = 45, message = "IP address must not exceed 45 characters")
        String ipAddress
) {}
