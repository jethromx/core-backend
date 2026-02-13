package com.mx.core.interfaces.rest.controller;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mx.core.application.port.in.AuthUseCase;
import com.mx.core.domain.model.SessionInfo;
import com.mx.core.interfaces.rest.dto.auth.AuthTokensResponse;
import com.mx.core.interfaces.rest.dto.auth.LoginRequest;
import com.mx.core.interfaces.rest.dto.auth.RefreshRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthUseCase auth;

    public AuthController(AuthUseCase auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthTokensResponse> login(
            @Valid @RequestBody LoginRequest req,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            HttpServletRequest request) {
        log.info("POST /api/v1/auth/login - User: {}", req.email());
        
        // Extract session information
        // Generate deviceId if not provided by client (using combination of User-Agent and IP for uniqueness)
        String deviceId = req.deviceId();
        if (deviceId == null || deviceId.isBlank()) {
            // Generate a stable deviceId based on User-Agent hash
            deviceId = "auto-" + generateDeviceId(userAgent);
        }
        String ipAddress = getClientIP(request);
        SessionInfo sessionInfo = new SessionInfo(deviceId, userAgent, ipAddress);
        
        var tokens = auth.login(req.email(), req.password(), sessionInfo);
        log.debug("Login response generated for user: {}", req.email());
        return ResponseEntity.ok(new AuthTokensResponse(
                tokens.accessToken(), tokens.accessTokenExpiresInSeconds(),
                tokens.refreshToken(), tokens.refreshTokenExpiresInSeconds(),
                tokens.tokenType()
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthTokensResponse> refresh(@Valid @RequestBody RefreshRequest req) {
        log.info("POST /api/v1/auth/refresh");
        var tokens = auth.refresh(req.refreshToken());
        log.debug("Token refresh response generated");
        return ResponseEntity.ok(new AuthTokensResponse(
                tokens.accessToken(), tokens.accessTokenExpiresInSeconds(),
                tokens.refreshToken(), tokens.refreshTokenExpiresInSeconds(),
                tokens.tokenType()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest req) {
        log.info("POST /api/v1/auth/logout");
        auth.logout(req.refreshToken());
        log.debug("Logout completed");
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(Authentication authentication) {
        log.info("POST /api/v1/auth/logout-all");
        UUID userId = UUID.fromString(authentication.getName());
        auth.logoutAll(userId);
        log.debug("Logout all completed for user: {}", userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Extrae la IP real del cliente considerando proxies y load balancers.
     */
    private String getClientIP(HttpServletRequest request) {
        String[] headers = {
            "X-Forwarded-For",
            "X-Real-IP",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
        };

        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // X-Forwarded-For puede contener múltiples IPs, tomar la primera
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }

        return request.getRemoteAddr();
    }
    
    /**
     * Generates a unique device ID based on User-Agent string.
     * Creates a short hash for consistent device identification across sessions.
     */
    private String generateDeviceId(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return java.util.UUID.randomUUID().toString();
        }
        
        // Generate a stable hash from User-Agent
        int hash = userAgent.hashCode();
        return String.format("%08x", hash);
    }
}
