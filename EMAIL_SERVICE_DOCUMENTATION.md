# Email Service

Sistema de envío de emails con arquitectura hexagonal implementado usando puertos y adaptadores.

## Arquitectura

```
Application Layer
    │
    ├─ EmailService (casos de uso)
    │
Domain Layer
    │
    ├─ EmailPort (interface)
    ├─ EmailMessage (value object)
    │
Infrastructure Layer
    │
    ├─ ConsoleEmailAdapter (desarrollo)
    └─ SmtpEmailAdapter (producción)
```

## Componentes

### 1. Domain Layer

#### EmailMessage
Value object que encapsula toda la información de un email:
- `to`: Destinatario principal (requerido)
- `cc`: Lista de destinatarios en copia
- `bcc`: Lista de destinatarios en copia oculta
- `subject`: Asunto (requerido)
- `body`: Cuerpo del mensaje (requerido)
- `html`: Flag que indica si el body es HTML

```java
EmailMessage message = EmailMessage.builder()
    .to("user@example.com")
    .cc("manager@example.com")
    .subject("Welcome!")
    .body("Hello, welcome to our platform")
    .html(false)
    .build();
```

#### EmailPort
Interface que define el contrato para adaptadores de email:
```java
public interface EmailPort {
    void send(EmailMessage message);
    boolean isAvailable();
}
```

### 2. Application Layer

#### EmailService
Servicio de aplicación que orquesta el envío de emails:

**Métodos principales:**
- `sendNotification(to, subject, body)` - Email de texto plano
- `sendHtmlNotification(to, subject, htmlBody)` - Email HTML
- `sendPasswordReset(to, resetToken, resetUrl)` - Email de reset de password
- `sendWelcome(to, userName)` - Email de bienvenida
- `isEmailServiceAvailable()` - Verifica disponibilidad del servicio

### 3. Infrastructure Layer

#### ConsoleEmailAdapter
Implementación para desarrollo que imprime los emails en la consola.
- ✅ Útil para desarrollo local
- ✅ No requiere configuración SMTP
- ✅ Muestra el contenido completo del email en los logs

#### SmtpEmailAdapter
Implementación para producción que envía emails reales vía SMTP.
- ✅ Soporta texto plano y HTML
- ✅ Soporta CC y BCC
- ✅ Configurable vía application.yml

## Configuración

### application.yml

```yaml
app:
  email:
    adapter: console  # 'console' para dev, 'smtp' para prod
    from: noreply@example.com
    from-name: Core Backend

# Solo necesario si adapter=smtp
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: ${EMAIL_USERNAME}
    password: ${EMAIL_PASSWORD}
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
```

### Variables de entorno

Para producción con SMTP:
```bash
export EMAIL_ADAPTER=smtp
export EMAIL_FROM=noreply@mycompany.com
export EMAIL_FROM_NAME="My Company"
export EMAIL_USERNAME=your-email@gmail.com
export EMAIL_PASSWORD=your-app-password
```

## Casos de Uso

### 1. Notificación Simple

```java
@Autowired
private EmailService emailService;

public void sendAlert(String userEmail) {
    emailService.sendNotification(
        userEmail,
        "Security Alert",
        "Your password was changed successfully"
    );
}
```

### 2. Email HTML

```java
public void sendReport(String email, String reportHtml) {
    emailService.sendHtmlNotification(
        email,
        "Monthly Report",
        reportHtml
    );
}
```

### 3. Password Reset

```java
public void initiatePasswordReset(User user) {
    String resetToken = generateResetToken(user);
    String resetUrl = buildResetUrl(resetToken);
    
    emailService.sendPasswordReset(
        user.getEmail(),
        resetToken,
        resetUrl
    );
}
```

### 4. Email de Bienvenida

```java
public void onUserRegistered(User user) {
    emailService.sendWelcome(
        user.getEmail(),
        user.getFullName()
    );
}
```

### 5. Email Personalizado con Builder

```java
EmailMessage message = EmailMessage.builder()
    .to("customer@example.com")
    .cc("support@mycompany.com")
    .subject("Order Confirmation")
    .body(buildOrderConfirmationHtml(order))
    .html(true)
    .build();

emailPort.send(message);
```

## Testing

### Test con Mock del EmailPort

```java
@Test
void sendNotification_Success() {
    // Arrange
    EmailPort mockPort = mock(EmailPort.class);
    EmailService service = new EmailService(mockPort);
    
    // Act
    service.sendNotification("user@test.com", "Subject", "Body");
    
    // Assert
    ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
    verify(mockPort).send(captor.capture());
    
    EmailMessage sent = captor.getValue();
    assertThat(sent.getTo()).isEqualTo("user@test.com");
    assertThat(sent.getSubject()).isEqualTo("Subject");
}
```

### Test de Integración

```java
@SpringBootTest
@TestPropertySource(properties = {
    "app.email.adapter=console"
})
class EmailServiceIntegrationTest {
    
    @Autowired
    private EmailService emailService;
    
    @Test
    void sendEmail_ConsoleAdapter_Success() {
        // Console adapter always succeeds
        assertDoesNotThrow(() ->
            emailService.sendNotification(
                "test@example.com",
                "Test",
                "Body"
            )
        );
    }
}
```

## Mejores Prácticas

### 1. Validación de Emails
El `EmailMessage` valida automáticamente los emails:
```java
// ❌ Esto lanzará IllegalArgumentException
EmailMessage.builder()
    .to("invalid-email")  // Sin @
    .subject("Test")
    .body("Body")
    .build();
```

### 2. Manejo de Errores
El `EmailService` lanza `EmailException` en caso de fallo:
```java
try {
    emailService.sendNotification(...);
} catch (EmailException e) {
    log.error("Failed to send email", e);
    // Retry logic o fallback
}
```

### 3. Verificar Disponibilidad
Antes de enviar emails masivos:
```java
if (emailService.isEmailServiceAvailable()) {
    users.forEach(user -> 
        emailService.sendNotification(...)
    );
} else {
    log.warn("Email service unavailable, queuing for later");
    // Queue para retry
}
```

### 4. Templates HTML
Para emails HTML, usar un template engine:
```java
@Service
public class EmailTemplateService {
    
    public String buildPasswordResetHtml(String userName, String resetUrl) {
        return """
            <!DOCTYPE html>
            <html>
            <body>
                <h1>Hi %s,</h1>
                <p>Click the link below to reset your password:</p>
                <a href="%s">Reset Password</a>
            </body>
            </html>
            """.formatted(userName, resetUrl);
    }
}
```

## Extensiones Futuras

### 1. Adapter para SendGrid
```java
public class SendGridEmailAdapter implements EmailPort {
    private final SendGrid sendGrid;
    
    @Override
    public void send(EmailMessage message) {
        // Implementación con SendGrid API
    }
}
```

### 2. Adapter para AWS SES
```java
public class AwsSesEmailAdapter implements EmailPort {
    private final SesClient sesClient;
    
    @Override
    public void send(EmailMessage message) {
        // Implementación con AWS SES SDK
    }
}
```

### 3. Email Queue (Async)
Para emails no críticos, usar una cola:
```java
@Service
public class AsyncEmailService {
    
    @Async
    public CompletableFuture<Void> sendAsync(EmailMessage message) {
        emailPort.send(message);
        return CompletableFuture.completedFuture(null);
    }
}
```

## Troubleshooting

### Gmail SMTP

Si usas Gmail, necesitas:
1. Habilitar "Acceso de apps menos seguras" o
2. Usar "Contraseñas de aplicación" (recomendado)

```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: xxxx-xxxx-xxxx-xxxx  # App password
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true
```

### Verificar Conexión SMTP

```java
@Autowired
private JavaMailSender mailSender;

@PostConstruct
public void testConnection() {
    try {
        mailSender.createMimeMessage();
        log.info("✅ SMTP connection OK");
    } catch (Exception e) {
        log.error("❌ SMTP connection failed", e);
    }
}
```

## Logs

En desarrollo (ConsoleAdapter):
```
================================================================================
📧 EMAIL SIMULATION (Console Adapter)
================================================================================
To: user@example.com
Subject: Welcome!
Type: Plain Text
--------------------------------------------------------------------------------
Body:
Hello, welcome to our platform
================================================================================
```

En producción (SmtpAdapter):
```
2026-02-16 10:30:15 INFO  SmtpEmailAdapter - Email sent successfully via SMTP to: user@example.com
```
