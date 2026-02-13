# Core Backend API - Bruno Collection

Colección de Bruno para probar el API de Core Backend.

## 📦 Requisitos

1. **Instalar Bruno:**
   ```bash
   # macOS
   brew install bruno
   
   # O descargar de: https://www.usebruno.com/downloads
   ```

2. **Backend corriendo:**
   ```bash
   cd ../
   ./gradlew bootRun
   ```

3. **Base de datos activa:**
   ```bash
   docker compose up -d postgres
   ```

## 🚀 Cómo usar

### 1. Abrir en Bruno

1. Abre Bruno
2. Click en "Open Collection"
3. Selecciona la carpeta `bruno/`

### 2. Seleccionar Entorno

- **Local:** Para desarrollo local (http://localhost:8080)
- **Production:** Para entorno de producción

### 3. Flujo de Autenticación

**Paso 1 - Login:**
```
POST /api/v1/auth/login
```
Esto guardará automáticamente el `accessToken` y `refreshToken` en las variables de entorno.

**Paso 2 - Usar el token:**
Todas las requests posteriores usarán automáticamente el `accessToken` en el header `Authorization`.

**Paso 3 - Refresh token (cuando expire):**
```
POST /api/v1/auth/refresh
```

## 📁 Estructura de Colecciones

```
bruno/
├── 01 - Health/
│   ├── Health Check
│   └── Health Check Detailed
│
├── 02 - Auth/
│   ├── Login Admin
│   ├── Login Test User
│   ├── Refresh Token
│   ├── Logout
│   └── Logout All Devices
│
├── 03 - Users/
│   ├── List Users
│   ├── Get User by ID
│   ├── Create User
│   ├── Update User
│   └── Delete User
│
├── 04 - Roles/
│   ├── List Roles
│   ├── Get Role by ID
│   ├── Create Role
│   ├── Update Role
│   ├── Delete Role
│   ├── Assign Permission to Role
│   └── Remove Permission from Role
│
├── 05 - Sessions/
│   ├── List My Sessions
│   ├── Get Session by ID
│   └── Revoke Session
│
└── 06 - Audit/
    ├── List Audit Events
    └── Get Audit Event by ID
```

## 🔑 Usuarios Precargados

### Admin (Superadmin)
- **Email:** admin@local.dev
- **Password:** Admin123!
- **Roles:** SUPERADMIN
- **Permisos:** Todos

### Test User (Usuario básico)
- **Email:** test@example.com
- **Password:** Test123!
- **Roles:** USER
- **Permisos:** READ_OWN_USER, UPDATE_OWN_USER

## 🎯 Ejemplos de Uso

### Crear un nuevo usuario

1. Login como admin
2. Ir a "03 - Users > Create User"
3. Ejecutar request
4. El nuevo usuario se creará con los datos del body

### Asignar un rol a usuario

1. Copiar el `userId` del usuario creado
2. Copiar el `roleId` del rol deseado (ej: de "List Roles")
3. Ir a "03 - Users > Update User"
4. Modificar el body con los `roleIds`

### Consultar auditoría

1. Login como admin
2. Ir a "06 - Audit > List Audit Events"
3. Ver todos los eventos de auditoría registrados

## 🔍 Variables de Entorno

Las siguientes variables se configuran automáticamente:

- `baseUrl`: URL base del API
- `apiPath`: Path del API (/api/v1)
- `accessToken`: Token JWT (se actualiza con login/refresh)
- `refreshToken`: Token de refresco (se actualiza con login)
- `userId`: ID del usuario autenticado

## 📝 Scripts de Tests

Cada request incluye scripts de test que:

1. Validan el código de respuesta
2. Guardan tokens en variables de entorno
3. Verifican la estructura de la respuesta
4. Extraen IDs para usar en otras requests

## ⚙️ Configuración Avanzada

### Headers Globales

Los headers se configuran automáticamente:
```
Authorization: Bearer {{accessToken}}
Content-Type: application/json
```

### Rate Limiting

El API tiene rate limiting configurado:
- **Login:** 5 requests / minuto
- **Otros endpoints:** 100 requests / minuto

Si ves error 429, espera un minuto antes de reintentar.

## 🐛 Troubleshooting

### Error 401 Unauthorized
- Verifica que hiciste login primero
- Verifica que el token no haya expirado (válido 15 min)
- Haz refresh del token si es necesario

### Error 403 Forbidden
- El usuario no tiene permisos para esa operación
- Usa el usuario admin para operaciones administrativas

### Error 404 Not Found
- Verifica que el ID usado existe
- Verifica que la URL es correcta

### Connection Refused
- Verifica que el backend esté corriendo: `./gradlew bootRun`
- Verifica que el puerto 8080 esté libre: `lsof -i:8080`

## 📚 Documentación Relacionada

- [API Documentation](../docs/README.md)
- [RBAC Documentation](../docs/RBAC_DOCUMENTATION.md)
- [Users CRUD API](../docs/USERS_CRUD_API.md)
- [Role CRUD Documentation](../docs/ROLE_CRUD_DOCUMENTATION.md)
- [Audit Documentation](../docs/AUDIT_DOCUMENTATION.md)
