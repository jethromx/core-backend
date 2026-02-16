package com.mx.core.domain.port;

import com.mx.core.domain.model.EmailMessage;

/**
 * Puerto de salida para el envío de emails.
 * 
 * <p>Define el contrato que deben cumplir los adaptadores de email (SMTP, SendGrid, etc.).
 * Esta interfaz pertenece al dominio y es implementada por la infraestructura.
 * 
 * <p><b>Arquitectura Hexagonal:</b>
 * <pre>
 * Application Layer (EmailService)
 *        ↓
 *   EmailPort (interface) ← Domain
 *        ↓
 * Infrastructure Layer (SmtpEmailAdapter, ConsoleEmailAdapter, etc.)
 * </pre>
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 */
public interface EmailPort {

    /**
     * Envía un mensaje de email.
     * 
     * @param message El mensaje a enviar
     * @throws com.mx.core.application.service.email.EmailException Si ocurre un error al enviar
     */
    void send(EmailMessage message);

    /**
     * Verifica si el adaptador de email está disponible.
     * 
     * @return true si el servicio está operativo, false en caso contrario
     */
    boolean isAvailable();
}
