package com.mx.core.cucumber.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import com.mx.core.application.service.auth.jwt.JwtTokenProvider;
import com.mx.core.infrastructure.security.jwt.JwtProperties;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

public class JwtSteps {

    private static final String TEST_SECRET = "test-secret-key-must-be-at-least-256-bits-long-for-hs256-algorithm";
    private JwtTokenProvider jwtProvider;
    private UUID userId;
    private String jti;
    private String token;
    private Jws<Claims> parsedToken;
    private Exception exception;

    public JwtSteps() {
        JwtProperties props = new JwtProperties("test-issuer", 15, 30, 5, TEST_SECRET);
        jwtProvider = new JwtTokenProvider(props);
    }

    @Dado("un usuario con ID {string}")
    public void unUsuarioConID(String id) {
        userId = UUID.fromString(id);
    }

    @Dado("un JTI {string}")
    public void unJTI(String jtiValue) {
        jti = jtiValue;
    }

    @Cuando("se genera un access token para el usuario")
    public void seGeneraUnAccessTokenParaElUsuario() {
        token = jwtProvider.generateAccessToken(userId, "test@example.com", List.of("USER"), List.of("users.read"));
        parsedToken = jwtProvider.parse(token);
    }

    @Cuando("se genera un refresh token para el usuario")
    public void seGeneraUnRefreshTokenParaElUsuario() {
        token = jwtProvider.generateRefreshToken(userId, jti);
        parsedToken = jwtProvider.parse(token);
    }

    @Entonces("el token contiene el ID del usuario")
    public void elTokenContieneElIDDelUsuario() {
        assertThat(parsedToken.getPayload().getSubject()).isEqualTo(userId.toString());
    }

    @Y("el token es del tipo {string}")
    public void elTokenEsDelTipo(String tipo) {
        Claims claims = parsedToken.getPayload();
        if (tipo.equals("access")) {
            assertThat(jwtProvider.isAccessToken(claims)).isTrue();
        } else if (tipo.equals("refresh")) {
            assertThat(jwtProvider.isRefreshToken(claims)).isTrue();
        }
    }

    @Y("el token contiene el JTI")
    public void elTokenContieneElJTI() {
        assertThat(parsedToken.getPayload().getId()).isEqualTo(jti);
    }

    @Dado("un token JWT inválido {string}")
    public void unTokenJWTInválido(String invalidToken) {
        token = invalidToken;
    }

    @Cuando("se intenta parsear el token")
    public void seIntentaParsearElToken() {
        try {
            parsedToken = jwtProvider.parse(token);
        } catch (Exception e) {
            exception = e;
        }
    }

    @Entonces("se lanza una excepción")
    public void seLanzaUnaExcepción() {
        assertThat(exception).isNotNull();
    }
}
