package com.mx.core.domain.exception;

/**
 * Excepción cuando un usuario no tiene permisos para acceder a un recurso.
 */
public class AccessDeniedException extends RuntimeException {
    
    public AccessDeniedException(String message) {
        super(message);
    }
    
    public AccessDeniedException(String message, Throwable cause) {
        super(message, cause);
    }
}
