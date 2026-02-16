# Documentación de Internacionalización (i18n)

## Descripción

El sistema implementa internacionalización (i18n) usando Spring MessageSource y ResourceBundle. Soporta múltiples idiomas y permite cambiar el idioma por petición HTTP.

## Arquitectura

### Componentes Principales

```
src/main/java/com/mx/core/
├── config/
│   └── I18nConfig.java                  # Configuración de i18n
└── application/service/i18n/
    └── I18nService.java                 # Servicio de internacionalización

src/main/resources/i18n/
├── messages_es.properties               # Mensajes en español
├── messages_en.properties               # Mensajes en inglés
├── validations_es.properties            # (Futuro) Validaciones en español
├── validations_en.properties            # (Futuro) Validaciones en inglés
├── errors_es.properties                 # (Futuro) Errores en español
└── errors_en.properties                 # (Futuro) Errores en inglés
```

## Configuración

### I18nConfig

```java
@Configuration
public class I18nConfig implements WebMvcConfigurer {
    
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = 
            new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames(
            "classpath:i18n/messages",
            "classpath:i18n/validations",
            "classpath:i18n/errors"
        );
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setDefaultLocale(new Locale("es"));
        return messageSource;
    }
    
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(Arrays.asList(
            new Locale("es"), 
            new Locale("en")
        ));
        resolver.setDefaultLocale(new Locale("es"));
        return resolver;
    }
}
```

**Características:**
- Locale por defecto: Español (es)
- Locales soportados: Español (es), Inglés (en)
- Encoding: UTF-8
- Detección automática mediante `Accept-Language` header
- Cambio de idioma mediante parámetro `?lang=es` o `?lang=en`

## Idiomas Soportados

| Código | Idioma | Archivo |
|--------|--------|---------|
| `es` | Español (por defecto) | `messages_es.properties` |
| `en` | Inglés | `messages_en.properties` |

## Uso

### 1. En Controladores REST

```java
@RestController
@RequiredArgsConstructor
public class UserController {
    
    private final I18nService i18nService;
    
    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable UUID id) {
        User user = userService.findById(id);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(i18nService.getMessage("user.not.found"));
        }
        return ResponseEntity.ok(user);
    }
}
```

### 2. Con Parámetros

```java
String message = i18nService.getMessage("validation.required", "Email");
// Español: "Email es requerido"
// Inglés: "Email is required"
```

### 3. Con Locale Específico

```java
Locale spanish = new Locale("es");
String message = i18nService.getMessage("auth.login.success", spanish);
```

### 4. Obtener Locale Actual

```java
Locale currentLocale = i18nService.getCurrentLocale();
```

### 5. Mensaje con Valor por Defecto

```java
String message = i18nService.getMessageOrDefault(
    "custom.key", 
    "Mensaje por defecto si no existe la clave"
);
```

## Cambio de Idioma por Cliente

### Opción 1: Header HTTP (Recomendado)

```bash
curl -H "Accept-Language: en" http://localhost:8080/api/v1/users
```

### Opción 2: Parámetro Query

```bash
curl "http://localhost:8080/api/v1/users?lang=en"
```

## Mensajes Disponibles

### Categoría: Aplicación (app)

| Clave | Español | Inglés |
|-------|---------|--------|
| `app.name` | Sistema Core Backend | Core Backend System |
| `app.welcome` | Bienvenido | Welcome |
| `app.version` | Versión | Version |

### Categoría: Autenticación (auth)

| Clave | Español | Inglés |
|-------|---------|--------|
| `auth.login.success` | Inicio de sesión exitoso | Login successful |
| `auth.login.failed` | Credenciales inválidas | Invalid credentials |
| `auth.logout.success` | Sesión cerrada exitosamente | Logged out successfully |
| `auth.token.invalid` | Token inválido o expirado | Invalid or expired token |
| `auth.token.expired` | Token expirado | Token expired |
| `auth.token.refreshed` | Token actualizado | Token refreshed |
| `auth.unauthorized` | No autorizado | Unauthorized |

### Categoría: Usuarios (user)

| Clave | Español | Inglés |
|-------|---------|--------|
| `user.created` | Usuario creado exitosamente | User created successfully |
| `user.updated` | Usuario actualizado exitosamente | User updated successfully |
| `user.deleted` | Usuario eliminado exitosamente | User deleted successfully |
| `user.not.found` | Usuario no encontrado | User not found |
| `user.already.exists` | El usuario ya existe | User already exists |
| `user.disabled` | Usuario deshabilitado | User disabled |

### Categoría: Roles (role)

| Clave | Español | Inglés |
|-------|---------|--------|
| `role.created` | Rol creado exitosamente | Role created successfully |
| `role.updated` | Rol actualizado exitosamente | Role updated successfully |
| `role.deleted` | Rol eliminado exitosamente | Role deleted successfully |
| `role.not.found` | Rol no encontrado | Role not found |
| `role.already.exists` | El rol ya existe | Role already exists |
| `role.in.use` | El rol está en uso | Role is in use |
| `role.assigned` | Rol asignado exitosamente | Role assigned successfully |

### Categoría: Archivos (file)

| Clave | Español | Inglés |
|-------|---------|--------|
| `file.uploaded` | Archivo subido exitosamente | File uploaded successfully |
| `file.downloaded` | Archivo descargado | File downloaded |
| `file.deleted` | Archivo eliminado exitosamente | File deleted successfully |
| `file.not.found` | Archivo no encontrado | File not found |
| `file.too.large` | El archivo es demasiado grande | File is too large |
| `file.invalid.type` | Tipo de archivo inválido | Invalid file type |
| `file.upload.failed` | Error al subir el archivo | File upload failed |

### Categoría: Validación (validation)

| Clave | Español | Inglés |
|-------|---------|--------|
| `validation.required` | {0} es requerido | {0} is required |
| `validation.invalid` | {0} es inválido | {0} is invalid |
| `validation.min.length` | {0} debe tener al menos {1} caracteres | {0} must be at least {1} characters |
| `validation.max.length` | {0} no puede exceder {1} caracteres | {0} cannot exceed {1} characters |
| `validation.email.invalid` | Email inválido | Invalid email |
| `validation.password.weak` | La contraseña es muy débil | Password is too weak |
| `validation.date.invalid` | Fecha inválida | Invalid date |

### Categoría: Paginación (pagination)

| Clave | Español | Inglés |
|-------|---------|--------|
| `pagination.page` | Página | Page |
| `pagination.size` | Tamaño | Size |
| `pagination.total` | Total | Total |
| `pagination.showing` | Mostrando {0} de {1} | Showing {0} of {1} |
| `pagination.no.results` | No se encontraron resultados | No results found |

### Categoría: CRUD (crud)

| Clave | Español | Inglés |
|-------|---------|--------|
| `crud.created` | {0} creado exitosamente | {0} created successfully |
| `crud.updated` | {0} actualizado exitosamente | {0} updated successfully |
| `crud.deleted` | {0} eliminado exitosamente | {0} deleted successfully |
| `crud.not.found` | {0} no encontrado | {0} not found |
| `crud.already.exists` | {0} ya existe | {0} already exists |

### Categoría: Exportación (export)

| Clave | Español | Inglés |
|-------|---------|--------|
| `export.generating` | Generando exportación... | Generating export... |
| `export.success` | Exportación generada exitosamente | Export generated successfully |
| `export.failed` | Error al generar la exportación | Failed to generate export |
| `export.format.invalid` | Formato de exportación inválido | Invalid export format |
| `export.downloaded` | Archivo exportado descargado | Exported file downloaded |
| `export.no.data` | No hay datos para exportar | No data to export |
| `export.no.headers` | Los headers son requeridos para la exportación | Headers are required for export |

### Categoría: Errores (error)

| Clave | Español | Inglés |
|-------|---------|--------|
| `error.internal` | Error interno del servidor | Internal server error |
| `error.bad.request` | Petición incorrecta | Bad request |
| `error.unauthorized` | No autorizado | Unauthorized |
| `error.forbidden` | Acceso prohibido | Forbidden |
| `error.not.found` | Recurso no encontrado | Resource not found |
| `error.conflict` | Conflicto con el estado actual | Conflict with current state |
| `error.validation` | Error de validación | Validation error |
| `error.database` | Error de base de datos | Database error |
| `error.network` | Error de conexión de red | Network connection error |

## Agregar Nuevos Mensajes

1. **Agregar al archivo español** (`messages_es.properties`):
```properties
# Nueva categoría
feature.success=La funcionalidad se ejecutó exitosamente
feature.failed=Error al ejecutar la funcionalidad
```

2. **Agregar al archivo inglés** (`messages_en.properties`):
```properties
# New category
feature.success=Feature executed successfully
feature.failed=Failed to execute feature
```

3. **Usar en el código**:
```java
String message = i18nService.getMessage("feature.success");
```

## Agregar Nuevo Idioma

1. **Crear archivo de propiedades**: `messages_fr.properties` (para francés)

2. **Agregar locale en I18nConfig**:
```java
resolver.setSupportedLocales(Arrays.asList(
    new Locale("es"),
    new Locale("en"),
    new Locale("fr")  // Nuevo idioma
));
```

3. **Traducir todos los mensajes** en el nuevo archivo.

## Mejores Prácticas

1. ✅ **Usar claves descriptivas**: `user.created` en lugar de `msg1`
2. ✅ **Agrupar por categoría**: prefijos como `auth.`, `user.`, `error.`
3. ✅ **Parametrizar mensajes**: `validation.required={0} es requerido`
4. ✅ **Mantener sincronizados**: Todos los idiomas deben tener las mismas claves
5. ✅ **Usar UTF-8**: Para caracteres especiales
6. ✅ **Mensajes neutros**: Evitar referencias culturales específicas

## Testing

### Test de Cambio de Idioma

```bash
# Español (por defecto)
curl http://localhost:8080/api/v1/users/invalid-id
# Respuesta: "Usuario no encontrado"

# Inglés
curl -H "Accept-Language: en" http://localhost:8080/api/v1/users/invalid-id
# Respuesta: "User not found"
```

### Test con Parámetro

```bash
curl "http://localhost:8080/api/v1/users/invalid-id?lang=en"
# Respuesta: "User not found"
```

## Troubleshooting

### Problema: Mensaje no se traduce

**Causa**: Clave no existe en el archivo de propiedades

**Solución**:
- Verificar que la clave existe en ambos archivos (`_es` y `_en`)
- Revisar la ortografía de la clave
- Reiniciar la aplicación después de agregar mensajes

### Problema: Caracteres especiales no se muestran correctamente

**Causa**: Encoding incorrecto

**Solución**:
- Verificar que los archivos `.properties` están en UTF-8
- Confirmar `messageSource.setDefaultEncoding("UTF-8")` en configuración

### Problema: Siempre muestra español aunque envíe header en inglés

**Causa**: AcceptHeaderLocaleResolver no configurado correctamente

**Solución**:
- Verificar que el bean `localeResolver()` está registrado
- Confirmar que el header es `Accept-Language: en` (no `Content-Language`)

## Referencias

- [Spring MessageSource](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/context/MessageSource.html)
- [Spring LocaleResolver](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/servlet/LocaleResolver.html)
- [ResourceBundle JavaDoc](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/ResourceBundle.html)
