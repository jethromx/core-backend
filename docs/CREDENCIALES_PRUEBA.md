# 🔑 Credenciales de Prueba - Core Backend

## 👥 Usuarios Precargados

### Admin Principal (admin@local.dev)
```
Email:    admin@local.dev
Password: Admin123!
Roles:    USER, ADMIN
Estado:   ACTIVE
```

**Permisos:** Todos los permisos (admin completo)

---

### Usuario de Prueba (test@example.com)
```
Email:    test@example.com
Password: Test123!
Roles:    USER, ADMIN
Estado:   ACTIVE
```

**Permisos:** Todos los permisos (admin completo)

---

## 🧪 Uso con Bruno

Las credenciales están configuradas en:
- **Archivo:** `bruno/environments/Local.bru`
- **Variables:**
  - `adminEmail`: admin@local.dev
  - `adminPassword`: Admin123!
  - `testUserEmail`: test@example.com
  - `testUserPassword`: Test123!

### Cómo Probar

1. **Abrir Bruno**
   ```bash
   # Instalar si no lo tienes
   brew install bruno
   ```

2. **Cargar colección**
   - Open Collection → Seleccionar carpeta `bruno/`
   - Seleccionar entorno "Local"

3. **Login**
   - Ir a `02 - Auth > Login Admin`
   - Ejecutar (Cmd/Ctrl + Enter)
   - ✅ El token se guarda automáticamente

4. **Usar otros endpoints**
   - Todos los endpoints usan el token automáticamente
   - No necesitas configurar nada más

---

## 🔄 Recrear Usuarios

Si necesitas recrear los usuarios:

### Opción 1: Limpiar y Recrear Base de Datos

```bash
# 1. Limpiar base de datos
docker compose exec postgres psql -U core -d core -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"

# 2. Ejecutar aplicación (crea tablas y usuarios automáticamente)
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### Opción 2: Verificar Usuarios Existentes

```bash
# Ver usuarios en la base de datos
docker compose exec postgres psql -U core -d core -c "SELECT email, first_name, last_name, status FROM users;"
```

---

## 🔐 Requisitos de Password

Los passwords deben cumplir con:
- Mínimo 8 caracteres
- Al menos 1 mayúscula
- Al menos 1 minúscula
- Al menos 1 número
- Al menos 1 carácter especial

Ejemplos válidos:
- ✅ `Admin123!`
- ✅ `Test123!`
- ✅ `Secure@2026`
- ❌ `admin123` (no tiene mayúscula ni especial)
- ❌ `PASSWORD` (no tiene número ni especial)

---

## 📝 Notas Importantes

### Perfil Dev vs Prod

- **Dev (`--spring.profiles.active=dev`):**
  - Carga usuarios de prueba automáticamente
  - TestDataLoader se ejecuta al iniciar
  - Logging más detallado

- **Prod:**
  - NO carga usuarios de prueba
  - Debes crear usuarios manualmente
  - Usar variables de entorno para configuración

### Cambiar Passwords

Para cambiar un password en desarrollo:

```sql
-- Conectar a la base de datos
docker compose exec postgres psql -U core -d core

-- Actualizar password (usar BCrypt hash)
-- Nota: Estos hashes son para 'NewPass123!'
UPDATE users SET password_hash = '$2a$10$ejemplo...' WHERE email = 'admin@local.dev';
```

O simplemente eliminar y recrear el usuario:

```bash
# Limpiar base de datos
docker compose exec postgres psql -U core -d core -c "TRUNCATE users CASCADE;"

# Reiniciar aplicación
./gradlew bootRun --args='--spring.profiles.active=dev'
```

---

## 🚀 Producción

**⚠️ IMPORTANTE:** Para producción:

1. **NO uses estos usuarios de prueba**
2. **Crea usuarios específicos de producción**
3. **Usa passwords fuertes y únicos**
4. **Configura JWT_SECRET con un valor seguro:**
   ```bash
   export JWT_SECRET=$(openssl rand -base64 32)
   ```

5. **Ejecuta en perfil prod:**
   ```bash
   ./gradlew bootRun --args='--spring.profiles.active=prod'
   ```

---

**Última actualización:** 13 de Febrero de 2026  
**Versión:** 1.0.0
