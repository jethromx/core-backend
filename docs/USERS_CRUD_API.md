# 👥 Users CRUD - Documentación de API

Documentación completa del CRUD de usuarios con búsqueda, paginación, filtros y soft delete.

---

## 📋 Endpoints Disponibles

### 1️⃣ Obtener Usuario Actual (Me)
```http
GET /api/v1/users/me
Authorization: Bearer {access_token}
```

**Autenticación:** Cualquier usuario autenticado

**Response 200:**
```json
{
  "id": "uuid",
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "status": "ACTIVE",
  "roles": [
    {
      "id": "uuid",
      "name": "USER",
      "description": "Regular User"
    }
  ],
  "createdAt": "2026-02-13T10:00:00Z"
}
```

---

### 2️⃣ Listar/Buscar Usuarios (con Filtros)
```http
GET /api/v1/users?query={text}&email={email}&status={status}&page={page}&size={size}
Authorization: Bearer {access_token}
```

**Autenticación:** `ADMIN` role requerido

**Parámetros Query:**
| Parámetro | Tipo | Requerido | Default | Descripción |
|-----------|------|-----------|---------|-------------|
| `query` | string | No | "" | Búsqueda en email, firstName, lastName |
| `email` | string | No | null | Filtro por email (partial match) |
| `status` | string | No | null | Filtro por status: `ACTIVE` o `DISABLED` |
| `page` | int | No | 0 | Número de página (0-indexed) |
| `size` | int | No | 20 | Tamaño de página |

**Ejemplos de uso:**

```bash
# Buscar todos los usuarios (paginado)
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users"

# Buscar usuarios por texto
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?query=john"

# Filtrar solo usuarios ACTIVOS
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?status=ACTIVE"

# Filtrar solo usuarios DESHABILITADOS
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?status=DISABLED"

# Filtrar por email
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?email=gmail.com"

# Combinar filtros
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?query=john&status=ACTIVE&page=0&size=10"

# Buscar usuarios deshabilitados que contengan "user" en su email
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?email=user&status=DISABLED"
```

**Response 200:**
```json
{
  "content": [
    {
      "id": "uuid",
      "email": "john.doe@example.com",
      "firstName": "John",
      "lastName": "Doe",
      "status": "ACTIVE",
      "roles": [...],
      "createdAt": "2026-02-13T10:00:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "total": 1
}
```

---

### 3️⃣ Obtener Usuario por ID
```http
GET /api/v1/users/{id}
Authorization: Bearer {access_token}
```

**Autenticación:** `ADMIN` role requerido

**Response 200:**
```json
{
  "id": "uuid",
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "status": "ACTIVE",
  "roles": [
    {
      "id": "uuid",
      "name": "USER",
      "description": "Regular User"
    }
  ],
  "createdAt": "2026-02-13T10:00:00Z"
}
```

**Response 404:**
```json
{
  "timestamp": "2026-02-13T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: {id}",
  "path": "/api/v1/users/{id}"
}
```

---

### 4️⃣ Crear Usuario
```http
POST /api/v1/users
Authorization: Bearer {access_token}
Content-Type: application/json
```

**Autenticación:** `ADMIN` role requerido

**Request Body:**
```json
{
  "email": "newuser@example.com",
  "password": "SecureP@ssw0rd",
  "firstName": "Jane",
  "lastName": "Smith",
  "roleIds": ["role-uuid-1", "role-uuid-2"]
}
```

**Validaciones:**
- `email`: requerido, formato válido, único
- `password`: requerido, mínimo 8 caracteres
- `firstName`: requerido
- `lastName`: requerido
- `roleIds`: opcional, array de UUIDs válidos

**Response 201 Created:**
```json
{
  "id": "new-uuid",
  "email": "newuser@example.com",
  "firstName": "Jane",
  "lastName": "Smith",
  "status": "ACTIVE",
  "roles": [
    {
      "id": "role-uuid-1",
      "name": "USER",
      "description": "Regular User"
    }
  ],
  "createdAt": "2026-02-13T10:05:00Z"
}
```

**Response 409 Conflict:**
```json
{
  "timestamp": "2026-02-13T10:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "User already exists with email: newuser@example.com",
  "path": "/api/v1/users"
}
```

---

### 5️⃣ Actualizar Usuario
```http
PUT /api/v1/users/{id}
Authorization: Bearer {access_token}
Content-Type: application/json
```

**Autenticación:** `ADMIN` role requerido

**Request Body:**
```json
{
  "firstName": "Jane Updated",
  "lastName": "Smith Updated",
  "status": "DISABLED"
}
```

**Campos actualizables:**
- `firstName`: string
- `lastName`: string
- `status`: `ACTIVE` | `DISABLED`

**⚠️ Nota:** El email NO se puede cambiar una vez creado el usuario.

**Response 200:**
```json
{
  "id": "uuid",
  "email": "user@example.com",
  "firstName": "Jane Updated",
  "lastName": "Smith Updated",
  "status": "DISABLED",
  "roles": [...],
  "createdAt": "2026-02-13T10:00:00Z"
}
```

---

### 6️⃣ Deshabilitar Usuario (Soft Delete)
```http
DELETE /api/v1/users/{id}
Authorization: Bearer {access_token}
```

**Autenticación:** `ADMIN` role requerido

**Descripción:** 
Implementa **soft delete** cambiando el status del usuario a `DISABLED`. El usuario NO se elimina físicamente de la base de datos, solo se deshabilita y ya no podrá iniciar sesión.

**Response 204 No Content**

**Response 404:**
```json
{
  "timestamp": "2026-02-13T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: {id}",
  "path": "/api/v1/users/{id}"
}
```

**Ejemplo:**
```bash
curl -X DELETE \
  -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users/user-uuid-123"
```

**Verificar que fue deshabilitado:**
```bash
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?status=DISABLED"
```

---

### 7️⃣ Asignar Roles a Usuario
```http
POST /api/v1/users/{id}/roles
Authorization: Bearer {access_token}
Content-Type: application/json
```

**Autenticación:** `ADMIN` role requerido

**Request Body:**
```json
{
  "roleIds": ["role-uuid-1", "role-uuid-2"]
}
```

**Response 200:**
```json
{
  "id": "uuid",
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "status": "ACTIVE",
  "roles": [
    {
      "id": "role-uuid-1",
      "name": "ADMIN",
      "description": "Administrator"
    },
    {
      "id": "role-uuid-2",
      "name": "USER",
      "description": "Regular User"
    }
  ],
  "createdAt": "2026-02-13T10:00:00Z"
}
```

---

## 🔍 Ejemplos de Búsqueda y Filtros

### Caso 1: Buscar usuarios activos con "admin" en su email
```bash
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?email=admin&status=ACTIVE"
```

### Caso 2: Listar todos los usuarios deshabilitados
```bash
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?status=DISABLED"
```

### Caso 3: Buscar usuarios por nombre
```bash
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?query=john"
```

### Caso 4: Paginación (página 2, 10 resultados)
```bash
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?page=1&size=10"
```

### Caso 5: Búsqueda combinada
```bash
# Buscar usuarios activos de Gmail
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?email=gmail.com&status=ACTIVE&size=50"
```

---

## 🎭 Flujo Completo: Gestión de Usuarios

### 1. Crear un usuario
```bash
ACCESS_TOKEN="your-admin-access-token"

curl -X POST \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "testuser@example.com",
    "password": "SecurePass123!",
    "firstName": "Test",
    "lastName": "User",
    "roleIds": []
  }' \
  "http://localhost:8080/api/v1/users"
```

### 2. Buscar el usuario creado
```bash
curl -H "Authorization: Bearer $ACCESS_TOKEN" \
  "http://localhost:8080/api/v1/users?email=testuser@example.com"
```

### 3. Asignar rol USER
```bash
# Primero obtener ID del rol USER
ROLE_ID=$(curl -H "Authorization: Bearer $ACCESS_TOKEN" \
  "http://localhost:8080/api/v1/roles" | jq -r '.[] | select(.name=="USER") | .id')

# Asignar rol
curl -X POST \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"roleIds\": [\"$ROLE_ID\"]}" \
  "http://localhost:8080/api/v1/users/{user-id}/roles"
```

### 4. Actualizar información
```bash
curl -X PUT \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test Updated",
    "lastName": "User Updated",
    "status": "ACTIVE"
  }' \
  "http://localhost:8080/api/v1/users/{user-id}"
```

### 5. Deshabilitar usuario (Soft Delete)
```bash
curl -X DELETE \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  "http://localhost:8080/api/v1/users/{user-id}"
```

### 6. Verificar que fue deshabilitado
```bash
curl -H "Authorization: Bearer $ACCESS_TOKEN" \
  "http://localhost:8080/api/v1/users?status=DISABLED"
```

---

## 📊 Estructura de Datos

### User
```typescript
{
  id: UUID,
  email: string,
  firstName: string,
  lastName: string,
  status: "ACTIVE" | "DISABLED",
  roles: Role[],
  createdAt: ISO8601 DateTime
}
```

### PageResponse<User>
```typescript
{
  content: User[],
  page: number,        // 0-indexed
  size: number,        // items per page
  total: number        // total items
}
```

---

## 🔐 Seguridad y Autorizacion

| Endpoint | Autenticación | Autorización |
|----------|---------------|--------------|
| `GET /users/me` | ✅ Required | Cualquier usuario autenticado |
| `GET /users` | ✅ Required | `ADMIN` role |
| `GET /users/{id}` | ✅ Required | `ADMIN` role |
| `POST /users` | ✅ Required | `ADMIN` role |
| `PUT /users/{id}` | ✅ Required | `ADMIN` role |
| `DELETE /users/{id}` | ✅ Required | `ADMIN` role |
| `POST /users/{id}/roles` | ✅ Required | `ADMIN` role |

---

## ✅ Características Implementadas

### ✅ CRUD Completo
- [x] **Create** - `POST /users`
- [x] **Read** - `GET /users/{id}`, `GET /users/me`
- [x] **Update** - `PUT /users/{id}`
- [x] **Delete** - `DELETE /users/{id}` (soft delete)
- [x] **List** - `GET /users` (con paginación)

### ✅ Búsqueda y Filtros
- [x] Búsqueda por texto en `email`, `firstName`, `lastName`
- [x] Filtro por `email` (partial match)
- [x] Filtro por `status` (`ACTIVE` | `DISABLED`)
- [x] Combinación de múltiples filtros

### ✅ Paginación
- [x] Parámetro `page` (0-indexed)
- [x] Parámetro `size` (default: 20)
- [x] Response con metadata: `page`, `size`, `total`

### ✅ Soft Delete
- [x] `DELETE /users/{id}` cambia status a `DISABLED`
- [x] Usuario no se elimina físicamente
- [x] Usuario deshabilitado no puede hacer login
- [x] Se puede filtrar usuarios por status para ver deshabilitados

### ✅ Gestión de Roles
- [x] Asignar roles al crear usuario
- [x] Actualizar roles con `POST /users/{id}/roles`
- [x] Response incluye roles completos (id, name, description)

---

## 🧪 Testing

### Test con cURL

```bash
# 1. Login como admin
LOGIN_RESPONSE=$(curl -X POST \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"admin123"}' \
  "http://localhost:8080/api/v1/auth/login")

TOKEN=$(echo $LOGIN_RESPONSE | jq -r '.accessToken')

# 2. Listar usuarios
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users"

# 3. Buscar usuarios activos
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?status=ACTIVE"

# 4. Crear usuario
NEW_USER=$(curl -X POST \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"test@example.com",
    "password":"test123",
    "firstName":"Test",
    "lastName":"User",
    "roleIds":[]
  }' \
  "http://localhost:8080/api/v1/users")

USER_ID=$(echo $NEW_USER | jq -r '.id')

# 5. Actualizar usuario
curl -X PUT \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Updated","lastName":"User","status":"ACTIVE"}' \
  "http://localhost:8080/api/v1/users/$USER_ID"

# 6. Deshabilitar (soft delete)
curl -X DELETE \
  -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users/$USER_ID"

# 7. Verificar que está deshabilitado
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?status=DISABLED"
```

---

## 📝 Notas Importantes

### Soft Delete vs Hard Delete

**Implementado: SOFT DELETE** ✅

- El usuario **NO** se elimina de la base de datos
- El status cambia de `ACTIVE` → `DISABLED`
- El usuario deshabilitado:
  - ✅ Permanece en la BD
  - ✅ Se puede filtrar con `?status=DISABLED`
  - ❌ NO puede hacer login
  - ❌ NO puede usar access tokens antiguos
  - ✅ Se puede reactivar cambiando status a `ACTIVE`

**Ventajas del Soft Delete:**
- Mantiene integridad referencial
- Permite auditoría completa
- Recuperación fácil si fue error
- Cumple con regulaciones de retención de datos

### Reactivar Usuario Deshabilitado

```bash
# Cambiar status de DISABLED a ACTIVE
curl -X PUT \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","status":"ACTIVE"}' \
  "http://localhost:8080/api/v1/users/{user-id}"
```

---

## 🎯 Casos de Uso Comunes

### 1. Dashboard de Administración
```bash
# Obtener estadísticas
ACTIVE=$(curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?status=ACTIVE&size=1" | jq '.total')

DISABLED=$(curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?status=DISABLED&size=1" | jq '.total')

echo "Usuarios activos: $ACTIVE"
echo "Usuarios deshabilitados: $DISABLED"
```

### 2. Búsqueda de Usuarios
```bash
# Búsqueda rápida por email
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users?email=john@example.com"
```

### 3. Gestión de Cuenta Suspendida
```bash
# 1. Deshabilitar usuario problemático
curl -X DELETE \
  -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/users/{user-id}"

# 2. Después de resolver, reactivar
curl -X PUT \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","status":"ACTIVE"}' \
  "http://localhost:8080/api/v1/users/{user-id}"
```

---

**Versión:** 1.0.0  
**Última actualización:** 13 de Febrero de 2026  
**Arquitectura:** Hexagonal (Ports & Adapters)  

✅ **CRUD Completo** | ✅ **Búsqueda con Filtros** | ✅ **Paginación** | ✅ **Soft Delete**
