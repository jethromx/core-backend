# Sistema de Auditoría y Trazabilidad

## Descripción General

Sistema completo de auditoría para compliance y seguridad que registra automáticamente:
- **Campos auditables** en todas las entidades core (createdAt, createdBy, updatedAt, updatedBy, deletedAt)
- **Event log** con eventos de seguridad y operaciones críticas
- **Trazabilidad completa** de todas las acciones de usuarios

---

## 📊 Características Implementadas

### 1. **Entidades Auditables**

Todas las entidades core extienden la clase base `Auditable`:

```java
@Entity
public class UserEntity extends Auditable {
    // Automáticamente incluye:
    // - createdAt: Instant
    // - createdBy: UUID (userId del creador)
    // - updatedAt: Instant (actualizado en cada save)
    // - updatedBy: UUID (userId del último modificador)
    // - deletedAt: Instant (soft delete)
}
```

**Entidades auditadas:**
- ✅ `UserEntity`
- ✅ `RoleEntity`
- ✅ `RefreshTokenEntity`

### 2. **Spring Data JPA Auditing**

El sistema usa `AuditorAware` para extraer automáticamente el userId del JWT:

```java
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {
    // Extrae userId del SecurityContext (JWT)
}
```

Los campos se actualizan automáticamente al hacer `save()`:
- **Primera vez**: `createdAt` y `createdBy` se establecen
- **Actualizaciones**: `updatedAt` y `updatedBy` se actualizan

### 3. **Audit Event Log**

Tabla `audit_events` que registra eventos de seguridad y operaciones:

| Campo | Descripción |
|-------|-------------|
| `id` | UUID único del evento |
| `event_type` | Tipo de evento (enum) |
| `user_id` | Usuario que ejecutó la acción |
| `username` | Email del usuario |
| `ip_address` | IP desde donde se ejecutó |
| `user_agent` | Navegador/app del usuario |
| `details` | Descripción textual |
| `metadata` | Datos adicionales en JSON |
| `timestamp` | Cuándo ocurrió |
| `success` | Si la operación fue exitosa |

### 4. **Tipos de Eventos**

```java
public enum AuditEventType {
    // Autenticación
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    LOGOUT,
    LOGOUT_ALL,
    TOKEN_REFRESH,
    TOKEN_REVOKED,
    SESSION_EXPIRED,
    
    // Gestión de Usuarios
    USER_CREATED,
    USER_UPDATED,
    USER_DELETED,
    USER_ENABLED,
    USER_DISABLED,
    PASSWORD_CHANGED,
    
    // Roles y Permisos
    ROLE_CREATED,
    ROLE_UPDATED,
    ROLE_DELETED,
    ROLE_ASSIGNED,
    ROLE_REMOVED,
    PERMISSIONS_UPDATED,
    
    // Seguridad
    UNAUTHORIZED_ACCESS_ATTEMPT,
    RATE_LIMIT_EXCEEDED,
    SUSPICIOUS_ACTIVITY,
    TOKEN_REUSE_DETECTED,
    
    // Sistema
    CONFIGURATION_CHANGED,
    DATA_EXPORTED,
    DATA_IMPORTED,
    BACKUP_CREATED,
    BACKUP_RESTORED
}
```

---

## 🔧 Uso del Sistema

### Registrar Eventos Manualmente

```java
@Service
public class MyService {
    
    @Autowired
    private AuditService auditService;
    
    public void createUser(User user) {
        // ... lógica de negocio ...
        
        // Registrar evento
        AuditEvent event = new AuditEvent(
            null,
            AuditEventType.USER_CREATED,
            currentUserId,
            currentUsername,
            ipAddress,
            userAgent,
            "User created: " + user.getEmail(),
            Map.of("userId", user.getId()),
            Instant.now(),
            true
        );
        auditService.logEvent(event);
    }
}
```

### Eventos Automáticos

Estos eventos se registran automáticamente:

#### Login Success/Failed
```java
// En AuthService.login()
auditService.logLoginSuccess(userId, email, ipAddress, userAgent);
auditService.logLoginFailed(email, ipAddress, userAgent, reason);
```

#### Token Reuse Detection
```java
// En AuthService.refresh()
auditService.logTokenReuseDetected(userId, jti, tokenFamily, ipAddress);
```

#### Logout
```java
// En AuthService.logout()
auditService.logLogout(userId, username, ipAddress);
```

---

## 🌐 API REST - Audit Endpoints

### 1. Ver mi historial de auditoría

```bash
GET /api/v1/audit/me?page=0&size=50
Authorization: Bearer {access_token}
```

**Respuesta:**
```json
[
  {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "eventType": "LOGIN_SUCCESS",
    "userId": "user-uuid",
    "username": "user@example.com",
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0...",
    "details": "User logged in successfully",
    "timestamp": "2026-02-13T13:00:00Z",
    "success": true
  }
]
```

### 2. Ver eventos por tipo (ADMIN)

```bash
GET /api/v1/audit/events?eventType=LOGIN_FAILED&page=0&size=50
Authorization: Bearer {admin_token}
```

### 3. Ver eventos fallidos (ADMIN)

```bash
GET /api/v1/audit/failed?page=0&size=50
Authorization: Bearer {admin_token}
```

### 4. Ver eventos recientes (ADMIN)

```bash
GET /api/v1/audit/recent?hours=24&page=0&size=50
Authorization: Bearer {admin_token}
```

---

## 🗄️ Consultas de Base de Datos

### Ver todos los login failures de un usuario

```sql
SELECT * FROM audit_events 
WHERE username = 'user@example.com' 
  AND event_type = 'LOGIN_FAILED'
  AND timestamp > NOW() - INTERVAL '1 day'
ORDER BY timestamp DESC;
```

### Ver actividad sospechosa

```sql
SELECT * FROM audit_events 
WHERE success = false 
  AND event_type IN ('UNAUTHORIZED_ACCESS_ATTEMPT', 'TOKEN_REUSE_DETECTED')
ORDER BY timestamp DESC
LIMIT 100;
```

### Ver cambios en un usuario específico

```sql
SELECT e.* FROM audit_events e
WHERE e.user_id = 'user-uuid'
  AND e.event_type IN ('USER_UPDATED', 'PASSWORD_CHANGED', 'ROLE_ASSIGNED')
ORDER BY timestamp DESC;
```

### Auditoría de creación/modificación de entidades

```sql
-- Ver quién creó un usuario
SELECT created_by, created_at FROM users WHERE id = 'user-uuid';

-- Ver última modificación de un role
SELECT updated_by, updated_at FROM roles WHERE id = 'role-uuid';

-- Ver registros soft-deleted
SELECT * FROM users WHERE deleted_at IS NOT NULL;
```

---

## 🔐 Seguridad y Compliance

### Protección de Datos

- Los eventos de auditoría se guardan en **transacción separada** (`REQUIRES_NEW`)
- Si el evento de auditoría falla, **no afecta** la operación principal
- Los logs nunca exponen contraseñas o tokens completos

### Retención de Datos

Considera implementar políticas de retención:

```sql
-- Eliminar eventos de más de 1 año (ejemplo)
DELETE FROM audit_events 
WHERE timestamp < NOW() - INTERVAL '1 year'
  AND event_type NOT IN ('TOKEN_REUSE_DETECTED', 'UNAUTHORIZED_ACCESS_ATTEMPT');
```

### Soft Delete

Las entidades pueden ser soft-deleted sin perder trazabilidad:

```java
userEntity.softDelete(currentUserId); // Establece deletedAt
repository.save(userEntity);

// Para restaurar:
userEntity.restore(); // Limpia deletedAt
repository.save(userEntity);
```

---

## 📈 Métricas y Monitoreo

### Queries Útiles para Dashboards

```sql
-- Logins exitosos vs fallidos (últimas 24h)
SELECT 
    event_type,
    COUNT(*) as count
FROM audit_events
WHERE timestamp > NOW() - INTERVAL '1 day'
  AND event_type IN ('LOGIN_SUCCESS', 'LOGIN_FAILED')
GROUP BY event_type;

-- Usuarios más activos
SELECT 
    user_id,
    username,
    COUNT(*) as actions
FROM audit_events
WHERE timestamp > NOW() - INTERVAL '7 days'
GROUP BY user_id, username
ORDER BY actions DESC
LIMIT 10;

-- Eventos de seguridad críticos
SELECT COUNT(*) as critical_events
FROM audit_events
WHERE success = false
  AND event_type IN (
      'TOKEN_REUSE_DETECTED',
      'UNAUTHORIZED_ACCESS_ATTEMPT',
      'RATE_LIMIT_EXCEEDED'
  )
  AND timestamp > NOW() - INTERVAL '1 day';
```

---

## 🚀 Próximas Mejoras

1. **Dashboard de Auditoría** - UI para visualizar eventos
2. **Alertas en Tiempo Real** - Notificaciones de eventos críticos
3. **Exportación de Reportes** - CSV/PDF para compliance
4. **Retención Automática** - Job para limpiar eventos antiguos
5. **Integración con SIEM** - Envío de eventos a sistemas externos

---

## 📋 Checklist de Compliance

✅ **GDPR**:
- Registro de quién accede a datos personales
- Trazabilidad de modificaciones
- Soft delete con posibilidad de restauración

✅ **SOC 2**:
- Auditoría de accesos
- Logging de cambios críticos
- Retención de eventos de seguridad

✅ **ISO 27001**:
- Monitoreo de eventos de seguridad
- Trazabilidad de acciones administrativas
- Detección de actividades sospechosas

---

## 🧪 Testing

Los tests ya están actualizados para incluir el `AuditService` mock.

Para verificar auditoría en tests:

```java
@Test
void shouldLogLoginSuccess() {
    // Act
    authService.login(email, password, sessionInfo);
    
    // Assert
    verify(auditService).logLoginSuccess(
        eq(userId),
        eq(email),
        eq(ipAddress),
        eq(userAgent)
    );
}
```

---

**Estado:** ✅ Implementación completa y funcional
**Build:** ✅ Todos los tests pasan
**Migraciones:** ✅ V4 aplicada (PostgreSQL y H2)
