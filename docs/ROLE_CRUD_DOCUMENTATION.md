# Role CRUD API Documentation

## Overview
API RESTful para administrar Roles con claves de permisos (permissionKeys) para autorización dinámica basada en roles (RBAC).

## Endpoints

### 1. Crear Role
**POST** `/api/v1/roles`

**Autorización:** `ROLE_ADMIN` (solo administradores)

**Request Body:**
```json
{
  "name": "ROLE_EDITOR",
  "description": "Editor role with read and write permissions",
  "permissionKeys": ["READ_POSTS", "EDIT_POSTS", "CREATE_POSTS"]
}
```

**Validaciones:**
- `name`: Requerido, 2-50 caracteres
- `description`: Requerido, máximo 255 caracteres
- `permissionKeys`: Requerido, conjunto de strings

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "ROLE_EDITOR",
  "description": "Editor role with read and write permissions",
  "permissionKeys": ["READ_POSTS", "EDIT_POSTS", "CREATE_POSTS"]
}
```

**Errores:**
- `400 Bad Request`: Datos de validación inválidos
- `401 Unauthorized`: Sin autenticación
- `403 Forbidden`: Usuario sin rol ADMIN
- `409 Conflict`: Ya existe un role con ese nombre

---

### 2. Listar Roles
**GET** `/api/v1/roles`

**Autorización:** `ROLE_ADMIN` o `ROLE_USER` (autenticado)

**Response (200 OK):**
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "ROLE_ADMIN",
    "description": "Administrator role",
    "permissionKeys": ["*"]
  },
  {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "name": "ROLE_USER",
    "description": "Basic user role",
    "permissionKeys": ["READ_POSTS"]
  }
]
```

**Errores:**
- `401 Unauthorized`: Sin autenticación
- `403 Forbidden`: Usuario no autenticado

---

### 3. Obtener Role por ID
**GET** `/api/v1/roles/{id}`

**Autorización:** `ROLE_ADMIN` o `ROLE_USER` (autenticado)

**Path Parameters:**
- `id` (UUID): ID del role

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "ROLE_MODERATOR",
  "description": "Moderator role",
  "permissionKeys": ["READ_POSTS", "EDIT_POSTS", "DELETE_POSTS"]
}
```

**Errores:**
- `401 Unauthorized`: Sin autenticación
- `403 Forbidden`: Usuario no autenticado
- `404 Not Found`: Role no encontrado

---

### 4. Actualizar Role
**PUT** `/api/v1/roles/{id}`

**Autorización:** `ROLE_ADMIN` (solo administradores)

**Path Parameters:**
- `id` (UUID): ID del role a actualizar

**Request Body:**
```json
{
  "description": "Updated moderator description",
  "permissionKeys": ["READ_POSTS", "EDIT_POSTS", "DELETE_POSTS", "BAN_USERS"]
}
```

**Validaciones:**
- `description`: Requerido, máximo 255 caracteres
- `permissionKeys`: Requerido, conjunto de strings

**Nota:** El campo `name` NO se puede modificar (inmutable después de creación)

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "ROLE_MODERATOR",
  "description": "Updated moderator description",
  "permissionKeys": ["READ_POSTS", "EDIT_POSTS", "DELETE_POSTS", "BAN_USERS"]
}
```

**Errores:**
- `400 Bad Request`: Datos de validación inválidos
- `401 Unauthorized`: Sin autenticación
- `403 Forbidden`: Usuario sin rol ADMIN
- `404 Not Found`: Role no encontrado

---

### 5. Eliminar Role
**DELETE** `/api/v1/roles/{id}`

**Autorización:** `ROLE_ADMIN` (solo administradores)

**Path Parameters:**
- `id` (UUID): ID del role a eliminar

**Response (204 No Content)**

**Errores:**
- `401 Unauthorized`: Sin autenticación
- `403 Forbidden`: Usuario sin rol ADMIN
- `404 Not Found`: Role no encontrado

---

## Seguridad

### Autenticación
Todos los endpoints requieren autenticación mediante JWT Bearer token:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Autorización
| Endpoint | ROLE_ADMIN | ROLE_USER |
|----------|------------|-----------|
| POST /api/v1/roles | ✅ | ❌ |
| GET /api/v1/roles | ✅ | ✅ |
| GET /api/v1/roles/{id} | ✅ | ✅ |
| PUT /api/v1/roles/{id} | ✅ | ❌ |
| DELETE /api/v1/roles/{id} | ✅ | ❌ |

## Casos de Uso

### 1. Crear nuevo role para editores
```bash
curl -X POST http://localhost:8080/api/v1/roles \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "ROLE_EDITOR",
    "description": "Content editor role",
    "permissionKeys": ["READ_POSTS", "EDIT_POSTS", "CREATE_POSTS"]
  }'
```

### 2. Consultar todos los roles disponibles
```bash
curl -X GET http://localhost:8080/api/v1/roles \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### 3. Actualizar permisos de un role
```bash
curl -X PUT http://localhost:8080/api/v1/roles/550e8400-e29b-41d4-a716-446655440000 \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Enhanced moderator role",
    "permissionKeys": ["READ_POSTS", "EDIT_POSTS", "DELETE_POSTS", "BAN_USERS", "MANAGE_COMMENTS"]
  }'
```

### 4. Eliminar un role
```bash
curl -X DELETE http://localhost:8080/api/v1/roles/550e8400-e29b-41d4-a716-446655440000 \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```

## Validaciones de Negocio

### Reglas de Creación
- ✅ El nombre debe ser único en el sistema
- ✅ El nombre debe tener formato `ROLE_*` (por convención)
- ✅ Los permissionKeys pueden estar vacíos pero no null
- ❌ No se puede crear un role con nombre duplicado

### Reglas de Actualización
- ✅ Se puede cambiar description y permissionKeys
- ❌ NO se puede cambiar el name (inmutable)
- ✅ El role debe existir

### Reglas de Eliminación
- ✅ El role debe existir
- ⚠️ **IMPORTANTE:** La eliminación es permanente

## Arquitectura

### Estructura Hexagonal
```
interfaces/rest/controller/
└── RoleController.java          # REST API endpoints

application/service/role/
├── RoleService.java              # Business logic
├── RoleNotFoundException.java   # Domain exception
└── RoleDuplicateException.java  # Domain exception

application/port/in/
├── RoleUseCase.java              # Use case interface
├── CreateRoleCommand.java        # Command DTO
└── UpdateRoleCommand.java        # Command DTO

application/port/out/
└── RoleRepositoryPort.java       # Repository interface

domain/model/
└── Role.java                     # Domain entity

infrastructure/persistence/
└── adapter/
    └── RoleRepositoryAdapter.java # JPA implementation
```

### Testing

#### Unit Tests
- ✅ **RoleServiceTest**: 10 tests - Business logic validation
- ✅ **RoleControllerTest**: 11 tests - REST API validation

#### Cobertura
- ✅ 98% total coverage (exceeds 90% target)
- ✅ 100% coverage en RoleService
- ✅ 100% coverage en RoleController

#### Ejecutar tests
```bash
./gradlew test --tests "*RoleServiceTest" --tests "*RoleControllerTest"
```

## Manejo de Errores

### Response Format
```json
{
  "timestamp": "2026-02-12T11:30:45.123Z",
  "status": 404,
  "error": "Not Found",
  "message": "Role not found with id: 550e8400-e29b-41d4-a716-446655440000",
  "path": "/api/v1/roles/550e8400-e29b-41d4-a716-446655440000"
}
```

### HTTP Status Codes
| Code | Description | Casos |
|------|-------------|-------|
| 200 | OK | GET/PUT exitoso |
| 201 | Created | POST exitoso |
| 204 | No Content | DELETE exitoso |
| 400 | Bad Request | Validación fallida |
| 401 | Unauthorized | Sin autenticación |
| 403 | Forbidden | Sin permisos |
| 404 | Not Found | Role no existe |
| 409 | Conflict | Nombre duplicado |
| 500 | Internal Server Error | Error del servidor |

## Próximos Pasos

### Funcionalidades Futuras
1. ✅ **CRUD Roles (COMPLETADO)**
2. 🔄 **CRUD Permissions**: Gestión de permisos individuales
3. 🔄 **CRUD Users**: Gestión completa de usuarios
4. 🔄 **User-Role Assignment**: Asignar/remover roles a usuarios
5. 🔄 **Permission Evaluation**: Verificar permisos específicos en endpoints
6. 🔄 **Audit Log**: Registro de cambios en roles y permisos

### Seguridad Avanzada
- **Permission-Based Authorization**: `@PreAuthorize("hasPermission('DELETE_POSTS')")`
- **Custom Permission Evaluator**: Evaluación dinámica de permisos
- **Role Hierarchy**: Herencia de roles (ADMIN > MODERATOR > USER)

## Referencias
- [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md) - Documentación completa de RBAC
- [Spring Security Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)
- [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/)
