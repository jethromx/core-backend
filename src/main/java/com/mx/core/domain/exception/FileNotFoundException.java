package com.mx.core.domain.exception;

/**
 * Excepción cuando un archivo no se encuentra en el sistema.
 */
public class FileNotFoundException extends RuntimeException {
    
    public FileNotFoundException(String message) {
        super(message);
    }
    
    public FileNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
