package com.mx.core.application.service.auth.jwt;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import com.mx.core.infrastructure.security.jwt.JwtProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Proveedor de tokens JWT para autenticación y autorización.
 * 
 * <p>Esta clase se encarga de generar y validar tokens JWT (JSON Web Tokens) utilizados
 * en el sistema de autenticación. Genera dos tipos de tokens:
 * 
 * <h3>Access Token</h3>
 * <ul>
 *   <li><b>Duración:</b> Corta (15 minutos por defecto)</li>
 *   <li><b>Uso:</b> Autenticación en cada request a la API</li>
 *   <li><b>Claims:</b> userId (sub), email, roles, typ=access</li>
 *   <li><b>Firma:</b> HMAC-SHA256 con secreto configurado</li>
 * </ul>
 * 
 * <h3>Refresh Token</h3>
 * <ul>
 *   <li><b>Duración:</b> Larga (30 días por defecto)</li>
 *   <li><b>Uso:</b> Obtener nuevos access tokens sin re-autenticarse</li>
 *   <li><b>Claims:</b> userId (sub), jti (JWT ID único), typ=refresh</li>
 *   <li><b>Almacenamiento:</b> Se guarda en BD para permitir revocación</li>
 * </ul>
 * 
 * <p><b>Seguridad:</b>
 * <ul>
 *   <li>Firma con HMAC-SHA256 usando un secreto de al menos 32 caracteres</li>
 *   <li>Validación de issuer (emisor) para prevenir tokens de otros sistemas</li>
 *   <li>Validación de expiración automática</li>
 *   <li>Refresh tokens pueden ser revocados individualmente</li>
 * </ul>
 * 
 * <p><b>Configuración:</b> Los parámetros se inyectan desde {@link JwtProperties}:
 * <pre>
 * app.security.jwt:
 *   secret: mi-secreto-super-seguro-de-32-chars
 *   issuer: core-api
 *   accessTtlMin: 15
 *   refreshTtlDays: 30
 * </pre>
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 * @see JwtProperties
 * @see io.jsonwebtoken.Jwts
 */
public class JwtTokenProvider {

    private final JwtProperties props;
    private final Key key;

    public JwtTokenProvider(JwtProperties props) {
        this.props = props;
        this.key = Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Genera un access token JWT de corta duración.
     * 
     * <p>El access token se usa para autenticar requests a la API. Contiene:
     * <ul>
     *   <li><b>sub:</b> ID del usuario (UUID)</li>
     *   <li><b>email:</b> Email del usuario</li>
     *   <li><b>roles:</b> Lista de roles (ej: ["ADMIN", "USER"])</li>
     *   <li><b>permissions:</b> Lista de permissions (ej: ["users.read", "users.write"])</li>
     *   <li><b>typ:</b> "access" (tipo de token)</li>
     *   <li><b>iat:</b> Fecha de emisión</li>
     *   <li><b>exp:</b> Fecha de expiración (iat + accessTtlMin)</li>
     *   <li><b>iss:</b> Emisor (issuer configurado)</li>
     * </ul>
     * 
     * @param userId ID único del usuario
     * @param email Email del usuario
     * @param roles Lista de nombres de roles del usuario
     * @param permissions Lista de permission keys del usuario
     * @return Token JWT firmado como String
     */
    public String generateAccessToken(UUID userId, String email, List<String> roles, List<String> permissions) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(props.accessTtlMin() * 60L);

        return Jwts.builder()
                .issuer(props.issuer())
                .subject(userId.toString())
                .claim("email", email)
                .claim("roles", roles)
                .claim("permissions", permissions)
                .claim("typ", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(UUID userId, String jti) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(props.refreshTtlDays() * 24L * 3600L);

        return Jwts.builder()
                .issuer(props.issuer())
                .subject(userId.toString())
                .id(jti)
                .claim("typ", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) key)
                .requireIssuer(props.issuer())
                .build()
                .parseSignedClaims(token);
    }

    public boolean isRefreshToken(Claims claims) {
        return "refresh".equals(claims.get("typ", String.class));
    }

    public boolean isAccessToken(Claims claims) {
        return "access".equals(claims.get("typ", String.class));
    }
}
