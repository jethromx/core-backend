# 🗄️ Flyway Database Migrations - Guía Completa

Esta guía documenta el uso de Flyway para gestionar migraciones de base de datos en el proyecto.

---

## 📋 Tabla de Contenidos

- [¿Qué es Flyway?](#-qué-es-flyway)
- [Configuración](#-configuración)
- [Estructura de Migraciones](#-estructura-de-migraciones)
- [Convenciones de Nombres](#-convenciones-de-nombres)
- [Crear Nueva Migración](#-crear-nueva-migración)
- [Ejecutar Migraciones](#-ejecutar-migraciones)
- [Verificar Estado](#-verificar-estado)
- [Buenas Prácticas](#-buenas-prácticas)
- [Troubleshooting](#-troubleshooting)

---

## 🎯 ¿Qué es Flyway?

Flyway es una herramienta de migración de bases de datos que permite:

- ✅ Versionamiento de esquema de base de datos
- ✅ Ejecución automática de migraciones al iniciar la aplicación
- ✅ Rastreo de qué migraciones se han ejecutado
- ✅ Rollback manual cuando sea necesario
- ✅ Trabajo en equipo sin conflictos de esquema

**Analogía:** Es como Git pero para tu base de datos.

---

## ⚙️ Configuración

### Dependencias (build.gradle)

```gradle
dependencies {
    // Flyway Core
    implementation 'org.flywaydb:flyway-core'
    
    // Soporte para PostgreSQL
    implementation 'org.flywaydb:flyway-database-postgresql'
}
```

### Configuración (application.yml)

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # Importante: NO usar "update" con Flyway
  
  flyway:
    enabled: true                    # Habilitar Flyway
    baseline-on-migrate: true        # Crear baseline si no existe
    locations: classpath:db/migration # Ubicación de scripts
    validate-on-migrate: true        # Validar checksums
```

**⚠️ IMPORTANTE:** Usa `ddl-auto: validate` con Flyway, NUNCA `update` o `create`.

---

## 📁 Estructura de Migraciones

```
src/main/resources/db/migration/
├── V1__create_initial_schema.sql      # Migración 1: Esquema inicial
├── V2__add_user_avatar_column.sql     # Migración 2: Agregar columna
├── V3__create_products_table.sql      # Migración 3: Nueva tabla
└── V4__add_indexes_for_performance.sql # Migración 4: Índices
```

Cada archivo es **inmutable** una vez ejecutado en producción.

---

## 📝 Convenciones de Nombres

### Formato Estándar

```
V{version}__{description}.sql
```

| Parte | Descripción | Ejemplo |
|-------|-------------|---------|
| **V** | Prefijo obligatorio (mayúscula) | `V` |
| **{version}** | Número de versión (secuencial) | `1`, `2`, `2.1`, `2.1.1` |
| **__** | Dos guiones bajos (separador) | `__` |
| **{description}** | Descripción con guiones bajos | `create_initial_schema` |
| **.sql** | Extensión | `.sql` |

### Ejemplos Válidos

```
✅ V1__create_initial_schema.sql
✅ V2__add_email_verification.sql
✅ V3__create_products_table.sql
✅ V3.1__add_product_category.sql
✅ V10__refactor_user_roles.sql
```

### Ejemplos Inválidos

```
❌ v1__create_schema.sql           (v minúscula)
❌ V1_create_schema.sql             (un solo guión)
❌ V1__create-schema.sql            (usar _ no -)
❌ migration.sql                     (sin formato Flyway)
❌ V1__CreateSchema.sql             (evitar CamelCase)
```

---

## 🆕 Crear Nueva Migración

### Paso 1: Determinar el Número de Versión

```bash
# Ver última migración
ls -la src/main/resources/db/migration/

# Si la última es V3__*, la nueva será V4__*
```

### Paso 2: Crear el Archivo

```bash
# Ubicación
src/main/resources/db/migration/V4__add_user_avatar.sql
```

### Paso 3: Escribir la Migración

```sql
-- ================================
-- Add avatar column to users table
-- Version: 4
-- Date: 2026-02-13
-- Author: Tu Nombre
-- ================================

-- Add new column
ALTER TABLE users ADD COLUMN avatar_url VARCHAR(500);

-- Add index if needed
CREATE INDEX idx_users_avatar ON users(avatar_url) WHERE avatar_url IS NOT NULL;

-- Update existing records (optional)
-- UPDATE users SET avatar_url = 'default-avatar.png' WHERE avatar_url IS NULL;
```

### Paso 4: Probar Localmente

```bash
# Reiniciar la aplicación para ejecutar la migración
./gradlew bootRun

# Verificar en logs
# Flyway debería mostrar: "Successfully applied 1 migration(s)"
```

---

## ▶️ Ejecutar Migraciones

### Automático (Recomendado)

Las migraciones se ejecutan **automáticamente** al iniciar la aplicación:

```bash
./gradlew bootRun
```

Logs que verás:

```
INFO  o.f.c.i.s.JdbcTableSchemaHistory : Creating Schema History table "public"."flyway_schema_history"
INFO  o.f.core.internal.command.DbValidate : Successfully validated 4 migration(s)
INFO  o.f.core.internal.command.DbMigrate : Current version of schema "public": 3
INFO  o.f.core.internal.command.DbMigrate : Migrating schema "public" to version "4 - add user avatar"
INFO  o.f.core.internal.command.DbMigrate : Successfully applied 1 migration to schema "public"
```

### Manual (Opcional)

```bash
# Usando Flyway CLI (si lo tienes instalado)
flyway migrate -url=jdbc:postgresql://localhost:5432/core \
               -user=core \
               -password=core \
               -locations=filesystem:src/main/resources/db/migration
```

---

## 🔍 Verificar Estado

### Ver Historial de Migraciones

Consulta la tabla especial de Flyway:

```sql
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```

Resultado:

```
installed_rank | version | description           | type | script                        | checksum    | installed_by | installed_on         | success
---------------|---------|----------------------|------|-------------------------------|-------------|--------------|---------------------|--------
1              | 1       | create initial schema| SQL  | V1__create_initial_schema.sql | 123456789   | core         | 2026-02-13 10:00:00 | true
2              | 2       | add email verification| SQL | V2__add_email_verification.sql| 987654321   | core         | 2026-02-13 10:05:00 | true
3              | 3       | create products table| SQL  | V3__create_products_table.sql | 456789123   | core         | 2026-02-13 10:10:00 | true
```

### Verificar Versión Actual

```sql
SELECT MAX(version) as current_version 
FROM flyway_schema_history 
WHERE success = true;
```

### Ver Info con Actuator

```bash
curl http://localhost:8080/actuator/flyway
```

---

## ✅ Buenas Prácticas

### 1. Una Migración = Un Cambio Lógico

```sql
-- ✅ BIEN: Enfocada en una funcionalidad
-- V4__add_user_avatar.sql
ALTER TABLE users ADD COLUMN avatar_url VARCHAR(500);
CREATE INDEX idx_users_avatar ON users(avatar_url);

-- ❌ MAL: Múltiples cambios no relacionados
-- V4__various_changes.sql
ALTER TABLE users ADD COLUMN avatar_url VARCHAR(500);
ALTER TABLE products ADD COLUMN discount DECIMAL(5,2);
CREATE TABLE categories (...);
```

### 2. Siempre Usar Transacciones

```sql
-- ✅ BIEN: Rollback automático si falla algo
BEGIN;

ALTER TABLE users ADD COLUMN avatar_url VARCHAR(500);
CREATE INDEX idx_users_avatar ON users(avatar_url);
UPDATE users SET avatar_url = 'default.png';

COMMIT;
```

### 3. Migraciones Reversibles (cuando sea posible)

```sql
-- Agregar columna (fácilmente reversible)
ALTER TABLE users ADD COLUMN phone VARCHAR(20);

-- Si necesitas revertir, crea nueva migración:
-- V5__remove_phone_column.sql
ALTER TABLE users DROP COLUMN phone;
```

### 4. Nunca Modificar Migraciones Ejecutadas

```sql
-- ❌ MAL: Modificar V2__add_email.sql después de ejecutarse

-- ✅ BIEN: Crear nueva migración
-- V5__fix_email_column.sql
ALTER TABLE users ALTER COLUMN email TYPE VARCHAR(320);
```

### 5. Usar IF EXISTS/IF NOT EXISTS

```sql
-- ✅ BIEN: Idempotente
ALTER TABLE users ADD COLUMN IF NOT EXISTS avatar_url VARCHAR(500);
CREATE INDEX IF NOT EXISTS idx_users_avatar ON users(avatar_url);

-- ❌ MAL: Falla si ya existe
ALTER TABLE users ADD COLUMN avatar_url VARCHAR(500);
```

### 6. Documentar Cambios Complejos

```sql
-- ================================
-- Migración: Normalizar estructura de roles
-- Problema: Roles y permisos estaban en una sola tabla
-- Solución: Separar en dos tablas con relación many-to-many
-- Impacto: Requiere migración de datos existentes
-- Rollback: Crear V8__rollback_role_normalization.sql
-- ================================

-- Código de migración...
```

### 7. Separar Schema y Seeds

```
✅ BIEN:
src/main/resources/db/migration/
├── V1__create_initial_schema.sql     # Solo DDL
└── (Seeds en DevSeedRunner.java)     # Datos de prueba en código

❌ MAL:
src/main/resources/db/migration/
└── V1__create_and_populate.sql       # DDL + Seeds mezclados
```

**Razón:** Los seeds de desarrollo no deben estar en migraciones de producción.

---

## 🐛 Troubleshooting

### Error: "Validate failed: Checksum mismatch"

**Causa:** Modificaste una migración ya ejecutada.

**Solución:**

```bash
# Opción 1: Reparar checksum (solo desarrollo)
# Conectar a BD y ejecutar:
UPDATE flyway_schema_history 
SET checksum = null 
WHERE version = '2';

# Opción 2: Revertir cambios en el archivo
git checkout src/main/resources/db/migration/V2__*.sql
```

### Error: "Migration V3 failed"

**Causa:** Error en el SQL de la migración.

**Solución:**

```bash
# 1. Verificar error en logs
tail -f logs/core-backend.log

# 2. Corregir el archivo SQL
vim src/main/resources/db/migration/V3__*.sql

# 3. Reparar Flyway
# Conectar a BD y ejecutar:
DELETE FROM flyway_schema_history WHERE version = '3' AND success = false;

# 4. Re-ejecutar
./gradlew bootRun
```

### Error: "Found non-empty schema(s) without schema history table"

**Causa:** BD tiene tablas pero Flyway no ha sido inicializado.

**Solución:**

Ya está configurado con `baseline-on-migrate: true` en application.yml.

Si persiste:

```bash
# Crear baseline manualmente
flyway baseline -url=jdbc:postgresql://localhost:5432/core \
                -user=core \
                -password=core
```

### Error: "Migration version 2.1 not applied"

**Causa:** Falta una migración intermedia.

**Solución:**

Flyway ejecuta migraciones en orden. Asegúrate de tener todas:

```bash
# Verificar que existan todas las versiones
ls -la src/main/resources/db/migration/
# V1, V2, V2.1, V3... (no puede faltar ninguna)
```

---

## 📊 Ejemplo Completo: Agregar Tabla de Productos

### V4__create_products_table.sql

```sql
-- ================================
-- Create products table
-- Version: 4
-- Date: 2026-02-13
-- Description: Add products catalog
-- ================================

BEGIN;

-- Create products table
CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    category VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ
);

-- Create indexes
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_price ON products(price);

-- Create audit table
CREATE TABLE product_audit (
    id BIGSERIAL PRIMARY KEY,
    product_id UUID NOT NULL,
    action VARCHAR(20) NOT NULL,
    changed_by VARCHAR(255),
    changed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    old_values JSONB,
    new_values JSONB
);

CREATE INDEX idx_product_audit_product ON product_audit(product_id);
CREATE INDEX idx_product_audit_date ON product_audit(changed_at);

COMMIT;
```

---

## 🔄 Workflow de Desarrollo

### 1. Trabajando en Nueva Funcionalidad

```bash
# 1. Crear branch
git checkout -b feature/products

# 2. Crear migración
touch src/main/resources/db/migration/V4__create_products_table.sql

# 3. Escribir SQL
vim src/main/resources/db/migration/V4__create_products_table.sql

# 4. Ejecutar localmente
./gradlew bootRun

# 5. Verificar que funciona
psql -h localhost -U core -d core -c "SELECT * FROM flyway_schema_history;"

# 6. Commit
git add src/main/resources/db/migration/V4__create_products_table.sql
git commit -m "feat: add products table migration"
```

### 2. Merge a Main

```bash
# 1. Pull request aprobado
git checkout main
git pull

# 2. Otros desarrolladores ejecutan
./gradlew bootRun
# Flyway detecta y ejecuta V4 automáticamente
```

### 3. Deploy a Producción

```bash
# 1. Build
./gradlew clean build

# 2. Deploy JAR
java -jar core-backend.jar --spring.profiles.active=prod

# Flyway ejecuta migraciones pendientes automáticamente
# Logs: "Successfully applied 1 migration(s)"
```

---

## 📚 Referencias

- [Flyway Official Documentation](https://flywaydb.org/documentation/)
- [Spring Boot + Flyway Guide](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization.migration-tool.flyway)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)

---

## 🔧 Troubleshooting

### Problema: Schema validation: missing table [tabla]

**Error:**
```
Schema validation: missing table [audit_events]
org.hibernate.tool.schema.spi.SchemaManagementException
```

**Causa:** 
- JPA intenta validar el schema antes de que Flyway ejecute las migraciones
- Flyway no se está ejecutando automáticamente (problema conocido en Spring Boot 4.x)

**Solución:**

1. **Cambiar configuración JPA** (Recomendado cuando usas Flyway):
```yaml
# application.yml
spring:
  jpa:
    hibernate:
      ddl-auto: none  # Cambiar de 'validate' a 'none'
```

**Razón**: Con Flyway, `ddl-auto: none` es la mejor práctica. Flyway gestiona completamente el schema.

2. **Aplicar migraciones manualmente** (si Flyway no ejecuta automáticamente):

```bash
# Usar script helper
./migrate_database.sh

# O manualmente
for file in src/main/resources/db/migration/*.sql; do
  docker compose exec -T postgres psql -U core -d core < "$file"
done
```

3. **Verificar tablas creadas**:
```bash
docker compose exec postgres psql -U core -d core -c "\dt"
```

### Problema: Flyway no ejecuta automáticamente en Spring Boot 4.x

**Síntomas:**
- Flyway está configurado (`enabled: true`)
- No hay tabla `flyway_schema_history`
- Migraciones no se aplican

**Workaround Temporal:**
```bash
# Usar script de migración manual
./migrate_database.sh
```

**Investigación Pendiente:**
- Spring Boot 4.x cambió la auto-configuración de Flyway
- APIs de `FlywayMigrationStrategy` ya no disponibles
- Considerar usar Flyway Gradle Plugin como alternativa

### Problema: Migración corrupta o errónea

**Solución:**

1. **Verificar estado de migraciones**:
```sql
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```

2. **Si necesitas reparar** (CUIDADO - solo en desarrollo):
```bash
# Limpiar schema completo
docker compose exec postgres psql -U core -d core -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"

# Re-aplicar migraciones
./migrate_database.sh
```

3. **En producción** - NUNCA borres datos:
- Crear nueva migración que corrija el problema
- Flyway maneja el historial correctamente

### Problema: Migraciones fuera de orden

**Error:**
```
Detected resolved migration not applied to database: 2
```

**Causa:** Alguien creó V4 antes de que V3 fuera merged.

**Solución:**
```yaml
# Permitir migraciones fuera de orden (temporal)
spring:
  flyway:
    out-of-order: true
```

**Mejor Práctica:** Coordinar numeración de versiones en el equipo.

---

## 🎯 Checklist de Migración

Antes de crear una migración, verifica:

- [ ] ✅ Número de versión correcto (siguiente secuencial)
- [ ] ✅ Formato de nombre: `V{n}__{description}.sql`
- [ ] ✅ SQL sintácticamente correcto
- [ ] ✅ Usa transacciones (BEGIN/COMMIT)
- [ ] ✅ Incluye IF EXISTS/IF NOT EXISTS cuando sea apropiado
- [ ] ✅ Documentación de cambios complejos
- [ ] ✅ Índices para columnas que se consultarán frecuentemente
- [ ] ✅ Constraints apropiados (NOT NULL, CHECK, FK)
- [ ] ✅ Probado localmente
- [ ] ✅ Sin seeds de datos (solo DDL)

---

**¿Dudas sobre Flyway?** Revisa la [documentación principal](README.md) o crea un issue.

**Core Backend v1.0.0** - Flyway Database Migrations  
*Última actualización: 13 de Febrero de 2026*
