# 🚀 Guía de Inicio Rápido - Core Backend

Esta guía te ayudará a tener el proyecto corriendo en **menos de 5 minutos**.

---

## 📋 Prerrequisitos

Verifica que tienes instalado:

```bash
# Java 21+
java --version
# Debería mostrar: openjdk 21.x.x

# Docker (para PostgreSQL)
docker --version
docker-compose --version

# Gradle (opcional, incluido como wrapper)
./gradlew --version
```

---

## ⚡ Inicio Rápido (5 pasos)

### 1️⃣ Clonar e Ingresar al Proyecto

```bash
git clone <repository-url>
cd core-backend
```

### 2️⃣ Iniciar Base de Datos

```bash
docker-compose up -d
```

Esto levanta PostgreSQL en `localhost:5432` con:
- **Base de datos**: `core`
- **Usuario**: `core`
- **Contraseña**: `core`

Verificar que esté corriendo:

```bash
docker ps
# Debería mostrar: postgres:16 corriendo en puerto 5432
```

### 3️⃣ Ejecutar la Aplicación

```bash
./gradlew bootRun
```

Espera a ver el mensaje:
```
Started CoreBackendApplication in X.XXX seconds
```

### 4️⃣ Verificar que Funciona

Abre tu navegador en:
```
http://localhost:8080/actuator/health
```

Deberías ver:
```json
{
  "status": "UP"
}
```

### 5️⃣ Acceder a Swagger UI

```
http://localhost:8080/swagger-ui.html
```

¡Listo! 🎉 El proyecto está corriendo.

---

## 🔐 Primer Login

### Usuario por Defecto (perfil dev)

El proyecto crea automáticamente un usuario administrador:

| Campo | Valor |
|-------|-------|
| **Email** | `admin@local.dev` |
| **Password** | `Admin12345!` |
| **Rol** | `ADMIN` |
| **Permisos** | Todos |

### Hacer Login con cURL

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@local.dev",
    "password": "Admin12345!"
  }'
```

**Respuesta:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 900
}
```

### Hacer Login con Swagger

1. Ve a `http://localhost:8080/swagger-ui.html`
2. Busca `POST /api/v1/auth/login`
3. Click en "Try it out"
4. Pega el body:
```json
{
  "email": "admin@local.dev",
  "password": "Admin12345!"
}
```
5. Click "Execute"
6. Copia el `accessToken`
7. Click en el botón "Authorize" (🔓) arriba
8. Pega: `Bearer <tu-access-token>`
9. Click "Authorize"

¡Ahora puedes probar todos los endpoints! 🚀

---

## 📝 Ejemplos de API

### 1. Obtener Mi Usuario

```bash
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <tu-access-token>"
```

**Respuesta:**

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "email": "admin@local.dev",
  "firstName": "Admin",
  "lastName": "Local",
  "status": "ACTIVE",
  "createdAt": "2026-02-13T10:30:00Z",
  "roles": [
    {
      "id": "650e8400-e29b-41d4-a716-446655440000",
      "name": "ADMIN",
      "description": "Administrators",
      "permissionKeys": ["users.read", "users.write", "roles.read", "roles.write"]
    }
  ]
}
```

### 2. Listar Usuarios (requiere rol ADMIN)

```bash
curl -X GET "http://localhost:8080/api/v1/users?page=0&size=10" \
  -H "Authorization: Bearer <tu-access-token>"
```

**Respuesta:**

```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "email": "admin@local.dev",
      "firstName": "Admin",
      "lastName": "Local",
      "status": "ACTIVE",
      "createdAt": "2026-02-13T10:30:00Z",
      "roles": ["ADMIN"]
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 10,
  "number": 0
}
```

### 3. Crear Usuario (requiere rol ADMIN)

```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Authorization: Bearer <tu-access-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "password": "Pass123!",
    "firstName": "Juan",
    "lastName": "Pérez"
  }'
```

**Respuesta:**

```json
{
  "id": "760e8400-e29b-41d4-a716-446655440000",
  "email": "usuario@example.com",
  "firstName": "Juan",
  "lastName": "Pérez",
  "status": "ACTIVE",
  "createdAt": "2026-02-13T11:00:00Z",
  "roles": []
}
```

### 4. Listar Roles

```bash
curl -X GET http://localhost:8080/api/v1/roles \
  -H "Authorization: Bearer <tu-access-token>"
```

**Respuesta:**

```json
[
  {
    "id": "650e8400-e29b-41d4-a716-446655440000",
    "name": "ADMIN",
    "description": "Administrators",
    "permissionKeys": ["users.read", "users.write", "roles.read", "roles.write"]
  }
]
```

### 5. Asignar Roles a Usuario

```bash
curl -X PUT http://localhost:8080/api/v1/users/760e8400-e29b-41d4-a716-446655440000/roles \
  -H "Authorization: Bearer <tu-access-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "roleIds": ["650e8400-e29b-41d4-a716-446655440000"]
  }'
```

### 6. Refresh Token

Cuando tu `accessToken` expire (después de 15 minutos por defecto):

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<tu-refresh-token>"
  }'
```

**Respuesta:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 900
}
```

### 7. Logout

```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<tu-refresh-token>"
  }'
```

---

## 🔧 Configuración Básica

### Cambiar Puerto

Edita `src/main/resources/application.yml`:

```yaml
server:
  port: 9090  # Cambia de 8080 a 9090
```

O usa variable de entorno:

```bash
SERVER_PORT=9090 ./gradlew bootRun
```

### Cambiar Secreto JWT (IMPORTANTE en producción)

```bash
export JWT_SECRET="tu-super-secreto-de-al-menos-32-caracteres-aqui"
./gradlew bootRun
```

O edita `application.yml`:

```yaml
app:
  security:
    jwt:
      secret: tu-super-secreto-de-al-menos-32-caracteres-aqui
```

### Deshabilitar Seed de Datos

Edita `src/main/resources/application-dev.yml`:

```yaml
app:
  seed:
    enabled: false  # Cambia a false
```

---

## 🐛 Solución de Problemas

### ❌ Error: "Failed to connect to database"

**Problema:** PostgreSQL no está corriendo

**Solución:**
```bash
docker-compose up -d
docker ps  # Verifica que esté corriendo
```

### ❌ Error: "Port 8080 already in use"

**Problema:** Otro proceso usa el puerto 8080

**Solución 1:** Cambia el puerto
```bash
SERVER_PORT=9090 ./gradlew bootRun
```

**Solución 2:** Mata el proceso que usa 8080
```bash
# macOS/Linux
lsof -ti:8080 | xargs kill -9

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### ❌ Error: "JWT secret too short"

**Problema:** El secreto JWT es muy corto

**Solución:** Usa al menos 32 caracteres
```bash
export JWT_SECRET="este-es-un-secreto-muy-largo-de-mas-de-32-caracteres"
./gradlew bootRun
```

### ❌ Error 401 Unauthorized

**Problema:** Token inválido o expirado

**Solución:**
1. Verifica que el token esté en el header: `Authorization: Bearer <token>`
2. Verifica que no haya expirado (15 minutos por defecto)
3. Usa el endpoint `/refresh` para obtener un nuevo token

### ❌ Error 403 Forbidden

**Problema:** No tienes permisos para ese endpoint

**Solución:**
1. Verifica que tu usuario tenga el rol necesario
2. Endpoints de ADMIN requieren rol `ADMIN`
3. Asigna roles usando el endpoint `/api/v1/users/{id}/roles`

---

## 📊 Verificar Logs

### Ver Logs en Consola

Los logs aparecen automáticamente en la consola donde corriste `bootRun`:

```
2026-02-13 10:30:45.123 [http-nio-8080-exec-1] INFO  c.m.c.i.r.c.AuthController - [correlationId=abc-123] [requestId=req-456] [userId=admin@local.dev] [POST /api/v1/auth/login] - User logged in successfully
```

### Ver Logs en Archivo

Los logs también se guardan en:

```bash
tail -f logs/core-backend.log
```

---

## 🧪 Ejecutar Tests

```bash
# Todos los tests
./gradlew test

# Ver reporte HTML
open build/reports/tests/test/index.html

# Ver cobertura
./gradlew jacocoTestReport
open build/reports/jacoco/test/html/index.html
```

---

## 🚀 Desplegar en Producción

### 1. Construir JAR

```bash
./gradlew clean build
```

El JAR se genera en: `build/libs/core-backend-0.0.1-SNAPSHOT.jar`

### 2. Ejecutar JAR

```bash
java -jar build/libs/core-backend-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=prod \
  --DB_URL=jdbc:postgresql://your-db-host:5432/core \
  --DB_USER=core \
  --DB_PASS=your-secure-password \
  --JWT_SECRET=your-super-secure-secret-min-32-chars
```

### 3. Variables de Entorno Requeridas

```bash
export DB_URL=jdbc:postgresql://your-db-host:5432/core
export DB_USER=core
export DB_PASS=your-secure-password
export JWT_SECRET=your-super-secure-secret-min-32-chars
export JWT_ISSUER=your-api-name
export CORS_ALLOWED_ORIGINS=https://your-frontend.com
```

---

## 📚 Siguiente Paso

Ahora que tienes el proyecto corriendo:

1. **Explora Swagger UI**: `http://localhost:8080/swagger-ui.html`
2. **Revisa la arquitectura**: [ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md)
3. **Lee sobre RBAC**: [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md)
4. **Configura el proyecto**: [CONFIGURATION.md](CONFIGURATION.md)
5. **Aprende sobre testing**: [TESTING.md](TESTING.md)

---

## 🎯 Prueba Rápida de Funcionalidades

Script de validación completo:

```bash
# Ejecutar script de validación
chmod +x test_security_pipeline.sh
./test_security_pipeline.sh
```

Este script prueba:
- ✅ Login exitoso
- ✅ Autenticación JWT
- ✅ Refresh token
- ✅ Control de acceso por roles
- ✅ Manejo de errores

---

**¡Listo! Ahora tienes todo funcionando. Happy Coding! 🚀**
