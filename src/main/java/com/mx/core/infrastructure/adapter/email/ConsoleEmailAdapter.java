package com.mx.core.infrastructure.adapter.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mx.core.domain.model.EmailMessage;
import com.mx.core.domain.port.EmailPort;

/**
 * Adaptador de email que imprime los mensajes en la consola.
 * 
 * <p>Útil para desarrollo y testing donde no se requiere envío real de emails.
 * Los mensajes se loguean en nivel INFO para facilitar la depuración.
 * 
 * <p><b>Uso recomendado:</b> Entornos de desarrollo y pruebas locales.
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 */
public class ConsoleEmailAdapter implements EmailPort {

    private static final Logger log = LoggerFactory.getLogger(ConsoleEmailAdapter.class);

    @Override
    public void send(EmailMessage message) {
        log.info("=".repeat(80));
        log.info("📧 EMAIL SIMULATION (Console Adapter)");
        log.info("=".repeat(80));
        log.info("To: {}", message.getTo());
        
        if (!message.getCc().isEmpty()) {
            log.info("CC: {}", message.getCc());
        }
        if (!message.getBcc().isEmpty()) {
            log.info("BCC: {}", message.getBcc());
        }
        
        log.info("Subject: {}", message.getSubject());
        log.info("Type: {}", message.isHtml() ? "HTML" : "Plain Text");
        log.info("-".repeat(80));
        log.info("Body:");
        log.info("{}", message.getBody());
        log.info("=".repeat(80));
    }

    @Override
    public boolean isAvailable() {
        return true; // Console adapter is always available
    }
}
