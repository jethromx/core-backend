package com.mx.core.interfaces.security;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mx.core.application.service.auth.jwt.JwtTokenProvider;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro de autenticación JWT que valida access tokens en cada request.
 * 
 * <p>Este filtro se ejecuta en cada petición HTTP y:
 * <ol>
 *   <li>Extrae el token JWT del header Authorization: Bearer &lt;token&gt;</li>
 *   <li>Valida el token (firma, expiración, issuer)</li>
 *   <li>Verifica que sea un access token (no refresh)</li>
 *   <li>Extrae userId y roles del token</li>
 *   <li>Crea un {@link UsernamePasswordAuthenticationToken} en el contexto de Spring Security</li>
 * </ol>
 * 
 * <p><b>Ubicación en la cadena de filtros:</b>
 * <pre>
 * JwtAuthenticationFilter
 *   → Spring Security FilterChain
 *     → @PreAuthorize en controllers
 *       → Lógica del endpoint
 * </pre>
 * 
 * <p><b>Manejo de errores:</b>
 * <ul>
 *   <li>Si no hay token: Continúa sin autenticar (para endpoints públicos)</li>
 *   <li>Si token es inválido: Loguea error y continúa sin autenticar</li>
 *   <li>Si token expiró: Loguea y continúa (cliente debe hacer refresh)</li>
 * </ul>
 * 
 * <p><b>Roles en Spring Security:</b>
 * Los roles del JWT se convierten a {@link SimpleGrantedAuthority} con prefijo "ROLE_".
 * Ejemplo: rol "ADMIN" en JWT → "ROLE_ADMIN" en Spring Security
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 * @see JwtTokenProvider
 * @see OncePerRequestFilter
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final JwtTokenProvider tokenProvider;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) {
        try {
            String path = req.getRequestURI();
            String auth = req.getHeader("Authorization");
            
            if (auth != null && auth.startsWith("Bearer ")) {
                log.debug("JWT authentication attempt for: {} {}", req.getMethod(), path);
                String token = auth.substring(7);
                Claims claims = tokenProvider.parse(token).getPayload();

                if (tokenProvider.isAccessToken(claims)) {
                    UUID userId = UUID.fromString(claims.getSubject());
                    List<String> roles = claims.get("roles", List.class);
                    List<String> permissions = claims.get("permissions", List.class);
                    
                    if (permissions == null) {
                        permissions = List.of();
                    }
                    
                    log.debug("Valid JWT token for user ID: {} with roles: {} and permissions: {}", userId, roles, permissions);

                    // Crear authorities desde roles (con prefijo ROLE_) y permissions (sin prefijo)
                    var roleAuthorities = roles.stream()
                            .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                            .toList();
                    
                    var permissionAuthorities = permissions.stream()
                            .map(SimpleGrantedAuthority::new)
                            .toList();
                    
                    var authorities = new java.util.ArrayList<org.springframework.security.core.GrantedAuthority>();
                    authorities.addAll(roleAuthorities);
                    authorities.addAll(permissionAuthorities);

                    var principal = userId.toString();
                    var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    log.debug("Token is not an access token for: {}", path);
                }
            } else {
                log.debug("No Bearer token for: {} {}", req.getMethod(), path);
            }
            chain.doFilter(req, res);
        } catch (ServletException | IOException e) {
            log.warn("JWT authentication failed: {}", e.getMessage());
            log.debug("JWT error detail:", e);
            // Token inválido/expirado => 401
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
}
