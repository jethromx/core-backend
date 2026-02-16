package com.mx.core.application.service.email;

/**
 * Excepción lanzada cuando ocurre un error en el envío de emails.
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 */
public class EmailException extends RuntimeException {

    public EmailException(String message) {
        super(message);
    }

    public EmailException(String message, Throwable cause) {
        super(message, cause);
    }
}
