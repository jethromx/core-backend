package com.mx.core.application.port.out;

public interface PasswordHasherPort {

    boolean matches(String rawPassword, String passwordHash);
    String hash(String rawPassword);
}
