# 🚀 Guía Rápida: Pipeline CI/CD

Esta guía te muestra cómo usar el pipeline de CI/CD en menos de 5 minutos.

---

## ✅ Pre-requisitos

- Repositorio en GitHub
- Permisos de escritura en GitHub Packages

---

## 🏃 Inicio Rápido

### 1. Push a Develop (Testing)

```bash
git checkout develop
git add .
git commit -m "feat: nueva funcionalidad"
git push origin develop
```

**¿Qué pasa?**
- ✅ Se ejecutan los tests
- ✅ Se compila el proyecto
- ✅ Se genera imagen Docker
- ✅ Tag: `develop`
- ✅ Publicación en GHCR

### 2. Crear Release (Production)

```bash
# Usando el script helper
./ci-cd.sh release 1.0.1

# O manualmente
git tag -a v1.0.1 -m "Release version 1.0.1"
git push origin v1.0.1
```

**¿Qué pasa?**
- ✅ Se ejecutan los tests
- ✅ Se compila el proyecto
- ✅ Se genera imagen Docker
- ✅ Tags múltiples: `1.0.1`, `1.0`, `1`, `latest`
- ✅ Publicación en GHCR
- ✅ Despliegue a producción (si está configurado)

---

## 🐳 Usar la Imagen Generada

### Pull desde GHCR

```bash
# Autenticarse (solo la primera vez)
echo $GITHUB_TOKEN | docker login ghcr.io -u <username> --password-stdin

# Pull de la imagen
docker pull ghcr.io/<owner>/core-backend:latest
```

### Ejecutar

```bash
docker run -d \
  -p 8080:8080 \
  -e JWT_SECRET="mi-secret-key-super-seguro-32chars" \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://host:5432/db" \
  -e SPRING_DATASOURCE_USERNAME="user" \
  -e SPRING_DATASOURCE_PASSWORD="pass" \
  --name core-backend \
  ghcr.io/<owner>/core-backend:latest
```

### Verificar

```bash
# Ver logs
docker logs -f core-backend

# Health check
curl http://localhost:8080/actuator/health
```

---

## 🛠️ Script Helper

El proyecto incluye `ci-cd.sh` para facilitar tareas comunes:

```bash
# Ver todos los comandos disponibles
./ci-cd.sh help

# Simular pipeline completo localmente
./ci-cd.sh simulate-ci

# Build local
./ci-cd.sh build

# Ejecutar tests
./ci-cd.sh test

# Generar reporte de cobertura
./ci-cd.sh coverage

# Build imagen Docker
./ci-cd.sh docker-build

# Ejecutar Docker localmente
./ci-cd.sh docker-run

# Detener Docker
./ci-cd.sh docker-stop

# Crear release
./ci-cd.sh release 1.0.1

# Ver workflows en GitHub
./ci-cd.sh workflows
```

---

## 📊 Ver el Pipeline en Acción

1. Ve a tu repositorio en GitHub
2. Click en la pestaña **Actions**
3. Verás todos los workflows ejecutándose
4. Click en cualquier workflow para ver logs detallados

---

## 🏷️ Estrategia de Versionado

### Semantic Versioning

```
MAJOR.MINOR.PATCH
  1  .  0  .  0
  
MAJOR: Cambios incompatibles en API
MINOR: Nueva funcionalidad (compatible)
PATCH: Bug fixes (compatible)
```

### Ejemplos

```bash
# Primera versión estable
git tag v1.0.0

# Nueva funcionalidad
git tag v1.1.0

# Bug fix
git tag v1.1.1

# Breaking changes
git tag v2.0.0
```

---

## 🔐 Configurar GitHub Container Registry

### 1. Habilitar Permisos

En tu repositorio:
1. Settings → Actions → General
2. Workflow permissions: **Read and write permissions**
3. ✅ Allow GitHub Actions to create and approve pull requests

### 2. Hacer Paquete Público (Opcional)

1. Ve a tu perfil → Packages
2. Encuentra `core-backend`
3. Settings → Change visibility → Public

---

## 🎯 Flujo Completo de Desarrollo

```bash
# 1. Feature Branch
git checkout -b feature/nueva-funcionalidad
# ... hacer cambios ...
git add .
git commit -m "feat: agregar nueva funcionalidad"
git push origin feature/nueva-funcionalidad

# 2. Crear Pull Request
# En GitHub: Create Pull Request a develop
# ✅ Pipeline ejecuta tests automáticamente

# 3. Merge a Develop
# En GitHub: Merge Pull Request
# ✅ Pipeline genera imagen con tag: develop

# 4. Merge a Main (cuando esté listo para producción)
git checkout main
git pull origin main
git merge develop
git push origin main

# 5. Crear Release
./ci-cd.sh release 1.0.1
# ✅ Pipeline genera imagen con tags: 1.0.1, 1.0, 1, latest
```

---

## 📦 Artefactos del Pipeline

Después de cada ejecución, puedes descargar:

- **Test Results** - Resultados detallados de tests
- **Coverage Report** - Reporte de cobertura JaCoCo
- **Application JAR** - JAR compilado (disponible 7 días)

---

## 🔧 Troubleshooting

### Pipeline Falla en Tests

```bash
# Ejecutar tests localmente
./ci-cd.sh test

# Ver detalles
./gradlew test --info
```

### Pipeline Falla en Docker Build

```bash
# Verificar que compila
./ci-cd.sh build

# Test Docker local (requiere Docker)
./ci-cd.sh docker-build
```

### No Puedo Pull la Imagen

```bash
# Autenticarse en GHCR
echo $GITHUB_TOKEN | docker login ghcr.io -u <username> --password-stdin

# Verificar permisos del paquete (debe ser público o tener acceso)
```

---

## 📚 Documentación Completa

Para más detalles, consulta:
- [docs/CI_CD_PIPELINE.md](../docs/CI_CD_PIPELINE.md) - Documentación completa
- [docs/DOCKER_CI_CD.md](../docs/DOCKER_CI_CD.md) - Docker y CI/CD
- [.github/workflows/ci-cd.yml](../.github/workflows/ci-cd.yml) - Código del pipeline

---

**¡Listo! Tu pipeline CI/CD está funcionando 🚀**

