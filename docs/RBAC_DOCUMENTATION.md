# Sistema de Autorización RBAC (Role-Based Access Control)

## Configuración

### 1. Habilitación de Method Security
**Archivo:** `SecurityConfig.java`

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)  // ✅ Habilita @PreAuthorize
public class SecurityConfig {
    // ...
}
```

## Roles Estándar

- **ROLE_ADMIN**: Acceso completo a todos los recursos
- **ROLE_USER**: Acceso limitado a recursos públicos y propios

## Uso de @PreAuthorize en Controllers

### Ejemplos Implementados

```java
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    // Cualquier usuario autenticado puede acceder
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication) {
        // ...
    }

    // Solo usuarios con rol ADMIN pueden acceder
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        // ...
    }
}
```

## Expresiones @PreAuthorize Disponibles

### Básicas
- `isAuthenticated()` - Usuario está autenticado
- `isAnonymous()` - Usuario no está autenticado
- `permitAll()` - Permite a todos (autenticados o no)

### Basadas en Roles
- `hasRole('ADMIN')` - Usuario tiene rol ADMIN
- `hasAnyRole('ADMIN', 'USER')` - Usuario tiene al menos uno de los roles
- `hasAuthority('ROLE_ADMIN')` - Similar a hasRole pero con nombre completo

### Complejas
- `hasRole('ADMIN') and isAuthenticated()` - Múltiples condiciones
- `hasRole('ADMIN') or hasRole('MANAGER')` - Condiciones OR
- `#userId == authentication.principal` - Acceso solo al propio recurso

## Flujo de Autorización

```
1. Cliente envía request con JWT
   ↓
2. JwtAuthenticationFilter extrae roles del token
   ↓
3. Roles se convierten a GrantedAuthority (ROLE_ADMIN, ROLE_USER)
   ↓
4. Spring Security crea Authentication con authorities
   ↓
5. @PreAuthorize evalúa la expresión antes de ejecutar el método
   ↓
6. Si cumple → Ejecuta método (200 OK)
   Si no cumple → Lanza AccessDeniedException (403 Forbidden)
```

## Estructura del JWT

```json
{
  "sub": "user-id-uuid",
  "email": "user@example.com",
  "roles": ["ADMIN", "USER"],  // ← Roles del usuario
  "typ": "access",
  "iat": 1770864897,
  "exp": 1770865797
}
```

## Respuestas HTTP

| Escenario | Status Code | Descripción |
|-----------|-------------|-------------|
| Sin autenticación | 403 Forbidden | No hay token JWT |
| Token inválido | 401 Unauthorized | Token expirado o mal formado |
| Sin rol requerido | 403 Forbidden | Usuario no tiene el rol necesario |
| Con rol correcto | 200 OK | Usuario autorizado |

## Endpoints Implementados

| Endpoint | Method | Autorización | Roles Permitidos |
|----------|--------|--------------|------------------|
| `/api/v1/auth/**` | ANY | Público | Todos |
| `/api/v1/users/me` | GET | `isAuthenticated()` | Cualquier usuario autenticado |
| `/api/v1/users/{id}` | GET | `hasRole('ADMIN')` | Solo ADMIN |

## Tests de Autorización

**Archivo:** `RoleBasedAuthorizationTest.java`

Pruebas implementadas:
- ✅ Extracción de roles del JWT
- ✅ Creación de Authentication con roles
- ✅ Verificación de roles específicos (hasRole)
- ✅ Acceso a endpoints según roles
- ✅ Múltiples roles en un token

## Ejemplos de Uso

### 1. Obtener datos del usuario actual (cualquier usuario autenticado)

```bash
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <access_token>"
```

**Respuesta (200 OK):**
```json
{
  "id": "user-id",
  "email": "user@example.com",
  "roles": [{"name": "USER"}],
  ...
}
```

### 2. Obtener usuario por ID (solo ADMIN)

```bash
curl -X GET http://localhost:8080/api/v1/users/{id} \
  -H "Authorization: Bearer <admin_token>"
```

**Respuesta con ADMIN (200 OK):**
```json
{
  "id": "user-id",
  "email": "admin@example.com",
  ...
}
```

**Respuesta sin ADMIN (403 Forbidden):**
```json
{
  "timestamp": "2026-02-12T...",
  "status": 403,
  "error": "Forbidden",
  "message": "Access Denied"
}
```

## Mejores Prácticas

1. **Prefiere anotaciones específicas**: Usa `@PreAuthorize` en lugar de configuración global
2. **Principio de menor privilegio**: Da solo los permisos necesarios
3. **Nombres de roles claros**: Usa nombres descriptivos (ADMIN, USER, MANAGER)
4. **Testea todos los casos**: Sin auth, con rol correcto, sin rol necesario
5. **Documenta los roles**: Mantén documentación de qué rol puede hacer qué

## Extensión Futura

### Agregar más roles:
```java
// En el JWT
"roles": ["USER", "MANAGER", "SUPPORT"]

// En el controller
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public ResponseEntity<?> updateUser(...) { }
```

### Permisos granulares:
```java
@PreAuthorize("hasAuthority('users:write')")
public ResponseEntity<?> createUser(...) { }
```

### Verificar propiedad de recurso:
```java
@PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal")
public ResponseEntity<?> getUser(@PathVariable UUID userId) { }
```
