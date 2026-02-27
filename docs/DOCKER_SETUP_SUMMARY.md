# 🐳 Configuración de Docker y CI/CD - Resumen

## Archivos Creados

Se han creado los siguientes archivos para facilitar el uso de Docker y CI/CD:

### 📦 Docker

1. **`Dockerfile`**
   - Construcción multi-stage optimizada
   - Imagen base: Eclipse Temurin 21 (Alpine)
   - Usuario no privilegiado para seguridad
   - Health check integrado
   - Tamaño optimizado (~200MB imagen final)

2. **`.dockerignore`**
   - Excluye archivos innecesarios del contexto Docker
   - Mejora tiempo de build
   - Reduce tamaño de imagen

3. **`docker-compose.yml` (actualizado)**
   - Servicio PostgreSQL (ya existía)
   - ✨ Nuevo: Servicio backend con health checks
   - Red privada entre servicios
   - Variables de entorno configurables

4. **`docker.sh`**
   - Script de utilidad para gestionar Docker
   - Comandos: build, run-all, logs, stop, clean, status, shell
   - Interfaz amigable con colores y mensajes
   - Ejecutable: `./docker.sh help`

### 🔄 CI/CD - GitHub Actions

5. **`.github/workflows/ci-cd.yml`**
   - Pipeline completo: test → build → docker
   - Ejecuta tests con PostgreSQL
   - Genera reportes de cobertura
   - Construye y publica imagen Docker en GHCR
   - Multi-arquitectura (amd64, arm64)
   - Se ejecuta en push/PR a main/develop

6. **`.github/workflows/docker-build.yml`**
   - Pipeline simplificado solo para Docker
   - Ejecución manual (workflow_dispatch)
   - Caché optimizado
   - Ideal para releases rápidos

### 📚 Documentación

7. **`docs/DOCKER_CI_CD.md`**
   - Guía completa de Docker y CI/CD
   - Ejemplos de uso local
   - Configuración de GitHub Actions
   - Despliegue en Kubernetes
   - Troubleshooting común

8. **`.env.example` (actualizado)**
   - Variables de Docker añadidas
   - JAVA_OPTS configurables
   - Documentación mejorada

9. **`README.md` (actualizado)**
   - Badges de Docker y CI/CD
   - Sección "Inicio Rápido con Docker"
   - Enlaces a documentación
   - Stack tecnológico actualizado

10. **`docs/DOCUMENTATION_INDEX.md` (actualizado)**
    - Nueva entrada para DOCKER_CI_CD.md
    - Sección DevOps actualizada

## 🚀 Uso Rápido

### Docker Local

```bash
# Construir y ejecutar todo
./docker.sh build
./docker.sh run-all

# Ver logs
./docker.sh logs

# Detener
./docker.sh stop
```

### CI/CD en GitHub

1. **Push a `main` o `develop`**
   - Se ejecuta automáticamente el pipeline completo
   - Tests → Build → Docker Image

2. **Crear tag versionado**
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
   - Genera imagen con tags: `v1.0.0`, `v1.0`, `v1`, `latest`

3. **Ver en GitHub**
   - Actions → CI/CD Pipeline
   - Packages → Imagen Docker publicada

### Descargar Imagen

```bash
# Autenticar
echo $GITHUB_TOKEN | docker login ghcr.io -u USERNAME --password-stdin

# Descargar
docker pull ghcr.io/tu-usuario/core-backend:latest

# Ejecutar
docker run -d \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/core \
  ghcr.io/tu-usuario/core-backend:latest
```

## ✅ Características Implementadas

### Docker
- ✅ Multi-stage build para optimización
- ✅ Imagen Alpine (ligera)
- ✅ Usuario no privilegiado
- ✅ Health checks
- ✅ Variables de entorno configurables
- ✅ Docker Compose completo
- ✅ Script de gestión amigable

### CI/CD
- ✅ Tests automatizados con PostgreSQL
- ✅ Reportes de cobertura
- ✅ Build de artefactos
- ✅ Construcción de imagen Docker
- ✅ Publicación en GitHub Container Registry
- ✅ Multi-arquitectura (amd64, arm64)
- ✅ Tags automáticos por versión
- ✅ Caché optimizado
- ✅ Attestation de artefactos

### Documentación
- ✅ Guía completa de uso
- ✅ Ejemplos prácticos
- ✅ Troubleshooting
- ✅ Mejores prácticas
- ✅ Integración con Kubernetes

## 📊 Estructura de Archivos

```
core-backend/
├── Dockerfile                      # ✨ NUEVO
├── .dockerignore                   # ✨ NUEVO
├── docker-compose.yml              # 📝 ACTUALIZADO
├── docker.sh                       # ✨ NUEVO (script de gestión)
├── .env.example                    # 📝 ACTUALIZADO
├── README.md                       # 📝 ACTUALIZADO
├── .github/
│   └── workflows/
│       ├── ci-cd.yml              # ✨ NUEVO
│       └── docker-build.yml       # ✨ NUEVO
└── docs/
    ├── DOCKER_CI_CD.md            # ✨ NUEVO (guía completa)
    └── DOCUMENTATION_INDEX.md     # 📝 ACTUALIZADO
```

## 🎯 Próximos Pasos Opcionales

### 1. Configurar GitHub Secrets (si usas servicios externos)
```
Settings → Secrets and variables → Actions
```

### 2. Personalizar Tags de Imagen
Editar `.github/workflows/ci-cd.yml`:
```yaml
tags: |
  type=semver,pattern={{version}}
  type=raw,value=latest
```

### 3. Configurar Kubernetes
Ver ejemplo en `docs/DOCKER_CI_CD.md`

### 4. Integrar con Docker Hub (opcional)
Cambiar registry de `ghcr.io` a `docker.io`

### 5. Monitoreo y Observabilidad
- Prometheus metrics: `http://localhost:8080/actuator/prometheus`
- Health check: `http://localhost:8080/actuator/health`

## 📝 Notas Importantes

1. **GitHub Container Registry (GHCR)**
   - Configurado por defecto
   - No requiere secrets adicionales
   - Usa `GITHUB_TOKEN` automático

2. **Permisos de GitHub Actions**
   - Settings → Actions → General
   - "Workflow permissions": Read and write permissions

3. **Multi-arquitectura**
   - Soporta AMD64 (Intel/AMD)
   - Soporta ARM64 (Apple Silicon, Graviton)

4. **Seguridad**
   - Imagen corre con usuario no privilegiado
   - Build attestation habilitado
   - Caché seguro con GitHub Actions

## 🆘 Troubleshooting Rápido

### Error: "Docker not running"
```bash
# Iniciar Docker Desktop
open -a Docker
```

### Error: "Permission denied" en docker.sh
```bash
chmod +x docker.sh
```

### Error en GitHub Actions: "Permission denied"
- Verificar permisos de workflow en Settings

### Imagen muy grande
- Revisar `.dockerignore`
- Usar multi-stage build (ya implementado)

## 📚 Documentación Relacionada

- [docs/DOCKER_CI_CD.md](DOCKER_CI_CD.md) - Guía completa
- [README.md](../README.md) - Documentación principal
- [docs/QUICKSTART.md](QUICKSTART.md) - Inicio rápido
- [docs/CONFIGURATION.md](CONFIGURATION.md) - Variables de entorno

---

**Estado:** ✅ Completado y funcional

**Fecha:** 23 de febrero de 2026

**Versión:** 1.0.0

