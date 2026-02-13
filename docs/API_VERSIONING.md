# API Versioning & Deprecation Policy

## 📋 Tabla de Contenidos

- [Estrategia de Versionado](#estrategia-de-versionado)
- [Política de Deprecación](#política-de-deprecación)
- [Ciclo de Vida de Versiones](#ciclo-de-vida-de-versiones)
- [Uso de Anotaciones](#uso-de-anotaciones)
- [Headers HTTP](#headers-http)
- [Migración Entre Versiones](#migración-entre-versiones)

---

## 🎯 Estrategia de Versionado

### URL-Based Versioning

Este proyecto utiliza **versionado basado en URL**:

```
https://api.example.com/api/v1/users
https://api.example.com/api/v2/users
```

### Formato de Versiones

- **Major version**: Cambios incompatibles (breaking changes)
- **Formato**: `v{major}` (ej: v1, v2, v3)
- **Ubicación**: En el path de la URL después de `/api/`

### Versiones Soportadas

Consulta las versiones disponibles en:

```bash
GET /api/versions
```

Respuesta:
```json
[
  {
    "version": "v1",
    "status": "current",
    "releaseDate": "2026-02-01",
    "deprecationDate": null,
    "sunsetDate": null,
    "notes": "Primera versión estable del API"
  }
]
```

---

## ⚠️ Política de Deprecación

### Principios

1. **Aviso Anticipado**: Mínimo 6 meses de aviso antes de eliminar un endpoint
2. **Ventana de Soporte**: Cada versión mayor se mantiene al menos 12 meses
3. **Comunicación**: Múltiples canales de notificación
4. **Migración Gradual**: Ambas versiones funcionan simultáneamente durante el período de transición

### Estados de un Endpoint

| Estado | Descripción | Headers | Duración |
|--------|-------------|---------|----------|
| **current** | Versión activa y recomendada | Ninguno | Indefinido |
| **deprecated** | Funciona pero se eliminará pronto | `Deprecation: true` | 6-12 meses |
| **sunset** | Ya no disponible | `410 Gone` | N/A |

### Timeline de Deprecación

```
Mes 0: Release de v2
       ├─ v1 marcada como "current"
       └─ Anuncio de nuevas features en v2

Mes 6: v1 marcada como "deprecated"
       ├─ Headers de deprecación activos
       ├─ Logs de advertencia
       └─ Notificación a clientes

Mes 12: v1 preparación para sunset
        ├─ Recordatorios finales
        └─ Guías de migración

Mes 18: v1 marcada como "sunset"
        ├─ Retorna 410 Gone
        └─ Mensaje con alternativas
```

---

## 🔄 Ciclo de Vida de Versiones

### Fase 1: Desarrollo (Preview)

```java
@ApiVersion(value = "2", preview = true, since = "2.0.0-beta")
@GetMapping("/api/v2/users")
public ResponseEntity<?> getUsersV2() {
    // Nueva implementación
}
```

- ⚠️ Puede cambiar sin aviso
- Solo para testing y feedback
- No usar en producción

### Fase 2: Current (Estable)

```java
@ApiVersion(value = "2", since = "2.0.0")
@GetMapping("/api/v2/users")
public ResponseEntity<?> getUsersV2() {
    // Implementación estable
}
```

- ✅ Producción ready
- Cambios solo retrocompatibles
- Soporte completo

### Fase 3: Deprecated

```java
@ApiDeprecated(
    since = "2.0.0",
    removeIn = "3.0.0",
    replacement = "GET /api/v2/users",
    reason = "Migrated to improved data structure"
)
@ApiVersion(value = "1", since = "1.0.0")
@GetMapping("/api/v1/users")
public ResponseEntity<?> getUsersV1() {
    // Implementación legacy
}
```

- ⚠️ Funciona pero con advertencias
- Headers HTTP de deprecación
- Mínimo 6 meses antes de sunset

### Fase 4: Sunset

```java
// Endpoint eliminado del código
// ApiVersionValidator retorna 410 Gone
```

- ❌ No disponible
- HTTP 410 Gone
- Mensaje con alternativas

---

## 🏷️ Uso de Anotaciones

### @ApiVersion

Marca la versión de un endpoint:

```java
@ApiVersion(value = "1", since = "1.0.0")
@GetMapping("/api/v1/users/{id}")
public ResponseEntity<UserDTO> getUser(@PathVariable String id) {
    // Implementación
}
```

**Parámetros:**
- `value`: Versión del API (requerido)
- `since`: Versión del proyecto desde la que existe
- `preview`: Si está en fase de preview/beta

### @ApiDeprecated

Marca un endpoint como deprecated:

```java
@ApiDeprecated(
    since = "1.2.0",
    removeIn = "2.0.0",
    replacement = "GET /api/v2/users/{id}",
    reason = "Migrated to v2 with enhanced security",
    documentationUrl = "https://docs.example.com/migration/v2"
)
@ApiVersion(value = "1", since = "1.0.0")
@GetMapping("/api/v1/users/{id}")
public ResponseEntity<UserDTO> getUserV1(@PathVariable String id) {
    // Implementación legacy
}
```

**Parámetros:**
- `since`: Versión en que se deprecó (requerido)
- `removeIn`: Versión en que se eliminará (requerido)
- `replacement`: Endpoint de reemplazo
- `reason`: Razón de la deprecación
- `documentationUrl`: Link a guía de migración

---

## 📡 Headers HTTP

### Endpoint Deprecated

Cuando accedes a un endpoint deprecated, recibirás estos headers:

```http
HTTP/1.1 200 OK
Deprecation: true
X-API-Deprecated-Since: 1.2.0
X-API-Remove-In: 2.0.0
X-API-Replacement: GET /api/v2/users/123
X-API-Deprecation-Reason: Migrated to v2 with enhanced security
Link: </api/v2/users/123>; rel="successor-version"
```

### Versión No Soportada

```http
HTTP/1.1 404 Not Found
Content-Type: application/json

{
  "error": "API version v3 is not supported",
  "supportedVersions": ["v1", "v2"]
}
```

### Versión Sunset

```http
HTTP/1.1 410 Gone
Content-Type: application/json

{
  "error": "API version v1 has been sunset and is no longer available",
  "supportedVersions": ["v2"]
}
```

---

## 🚀 Migración Entre Versiones

### Paso 1: Consultar Versiones Disponibles

```bash
curl -X GET http://localhost:8080/api/versions
```

### Paso 2: Revisar Deprecaciones

Monitorea los headers `Deprecation` en tus respuestas:

```bash
curl -I http://localhost:8080/api/v1/users/me
```

Si ves `Deprecation: true`, planifica la migración.

### Paso 3: Consultar Documentación

```bash
curl -X GET http://localhost:8080/api/versions/policy
```

### Paso 4: Actualizar Cliente

```javascript
// Antes
const response = await fetch('http://api.example.com/api/v1/users/123');

// Después
const response = await fetch('http://api.example.com/api/v2/users/123');
```

### Paso 5: Testing

- Testea en ambiente de desarrollo
- Verifica que no hay breaking changes
- Valida todos los casos de uso

---

## 🔧 Configuración

### Agregar Nueva Versión Soportada

Edita `ApiVersionValidator.java`:

```java
private static final Set<String> SUPPORTED_VERSIONS = Set.of("v1", "v2");
```

### Marcar Versión como Sunset

```java
private static final Set<String> SUNSET_VERSIONS = Set.of("v1");
```

### Actualizar Info de Versiones

Edita `ApiVersionController.java`:

```java
List<ApiVersionInfo> versions = List.of(
    new ApiVersionInfo(
        "v1",
        "deprecated",
        LocalDate.of(2026, 2, 1),
        LocalDate.of(2026, 8, 1),
        LocalDate.of(2027, 2, 1),
        "Legacy version - migrate to v2"
    ),
    new ApiVersionInfo(
        "v2",
        "current",
        LocalDate.of(2026, 8, 1),
        null,
        null,
        "Current stable version"
    )
);
```

---

## 📊 Monitoreo

### Logs de Deprecación

Los endpoints deprecated generan logs de advertencia:

```
WARN - Deprecated endpoint accessed: GET /api/v1/users/123 - Will be removed in version 2.0.0
```

Usa estos logs para:
- Identificar clientes que necesitan actualizar
- Medir uso de endpoints deprecated
- Planificar comunicaciones con usuarios

### Métricas

Configura alertas para:
- Uso de endpoints deprecated > threshold
- Intentos de acceso a versiones sunset
- Distribución de tráfico por versión

---

## ✅ Checklist de Implementación

Al crear una nueva versión:

- [ ] Actualizar `SUPPORTED_VERSIONS` en `ApiVersionValidator`
- [ ] Crear controladores con anotación `@ApiVersion`
- [ ] Documentar cambios incompatibles
- [ ] Actualizar `ApiVersionController` con info de la versión
- [ ] Marcar versión anterior como deprecated (si aplica)
- [ ] Comunicar a usuarios sobre nueva versión
- [ ] Establecer fecha de sunset para versión anterior

Al deprecar una versión:

- [ ] Agregar anotación `@ApiDeprecated` a endpoints
- [ ] Establecer fecha de sunset (mínimo 6 meses)
- [ ] Crear guía de migración
- [ ] Notificar a usuarios activos
- [ ] Configurar alertas de monitoreo
- [ ] Actualizar documentación

Al hacer sunset de una versión:

- [ ] Agregar versión a `SUNSET_VERSIONS`
- [ ] Remover código legacy
- [ ] Notificación final a usuarios
- [ ] Actualizar documentación
- [ ] Limpiar tests antiguos

---

## 🔗 Referencias

- [RFC 8594 - Sunset HTTP Header](https://tools.ietf.org/html/rfc8594)
- [RFC 8288 - Web Linking](https://tools.ietf.org/html/rfc8288)
- [API Deprecation Guidelines - Google](https://cloud.google.com/apis/design/versioning)
- [Microsoft API Guidelines](https://github.com/microsoft/api-guidelines)

---

**Última actualización:** 13 de febrero de 2026  
**Versión del documento:** 1.0.0
