package com.mx.core.application.service.auth;

public class AuthException extends RuntimeException {
    public AuthException(String code) {
        super(code);
    }
}
