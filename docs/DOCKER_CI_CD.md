# CI/CD Pipeline y Docker

Este proyecto incluye pipelines automatizados de GitHub Actions para compilar, probar y generar imágenes Docker.

## 📋 Contenido

- [Workflows Disponibles](#workflows-disponibles)
- [Configuración](#configuración)
- [Uso Local de Docker](#uso-local-de-docker)
- [Despliegue](#despliegue)

## 🔄 Workflows Disponibles

### 1. CI/CD Pipeline Completo (`ci-cd.yml`)

Pipeline completo que ejecuta:
- ✅ Tests unitarios y de integración
- 📊 Generación de reportes de cobertura
- 🏗️ Compilación del proyecto
- 🐳 Construcción y publicación de imagen Docker

**Se ejecuta en:**
- Push a `main` o `develop`
- Pull requests a `main` o `develop`
- Tags con formato `v*` (ej: `v1.0.0`)

**Jobs:**
1. **test**: Ejecuta los tests con PostgreSQL
2. **build**: Compila la aplicación
3. **docker**: Construye y publica la imagen Docker

### 2. Docker Build Only (`docker-build.yml`)

Pipeline simplificado que solo construye y publica la imagen Docker.

**Se ejecuta en:**
- Push a `main`
- Manualmente desde GitHub Actions (workflow_dispatch)

## ⚙️ Configuración

### Prerrequisitos

1. **GitHub Container Registry (GHCR)**
   - Los workflows están configurados para usar GHCR automáticamente
   - No requiere configuración adicional de secrets
   - Usa el token `GITHUB_TOKEN` que se genera automáticamente

2. **Permisos del Repositorio**
   - Ve a `Settings > Actions > General`
   - En "Workflow permissions", selecciona "Read and write permissions"

### Variables de Entorno

El pipeline usa las siguientes variables:
- `REGISTRY`: `ghcr.io` (GitHub Container Registry)
- `IMAGE_NAME`: Nombre del repositorio automáticamente

### Tags de la Imagen Docker

Las imágenes se etiquetan automáticamente:
- `latest`: Última versión de la rama principal
- `main`, `develop`: Por nombre de rama
- `v1.0.0`, `v1.0`, `v1`: Para releases versionados
- `sha-abc123`: Por commit SHA
- `main-abc123`: Rama y commit SHA

## 🐳 Uso Local de Docker

### Construcción Local

```bash
# Construir la imagen
docker build -t core-backend:local .

# Construir con argumentos específicos
docker build \
  --build-arg JAVA_OPTS="-Xmx1g" \
  -t core-backend:local .
```

### Ejecutar Localmente

```bash
# Ejecutar con PostgreSQL (usando docker-compose existente)
docker-compose up -d postgres

# Ejecutar la aplicación
docker run -d \
  --name core-backend \
  --network host \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/core \
  -e SPRING_DATASOURCE_USERNAME=core \
  -e SPRING_DATASOURCE_PASSWORD=core \
  -e JWT_SECRET=your-secret-key-here \
  -p 8080:8080 \
  core-backend:local

# Ver logs
docker logs -f core-backend

# Verificar health
curl http://localhost:8080/actuator/health
```

### Docker Compose Completo

Puedes extender el `docker-compose.yml` existente:

```yaml
services:
  postgres:
    # ... configuración existente ...

  backend:
    image: ghcr.io/tu-usuario/core-backend:latest
    # O para desarrollo local:
    # build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/core
      SPRING_DATASOURCE_USERNAME: core
      SPRING_DATASOURCE_PASSWORD: core
      JWT_SECRET: ${JWT_SECRET}
      JAVA_OPTS: "-Xmx512m -Xms256m"
    depends_on:
      postgres:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "wget", "--no-verbose", "--tries=1", "--spider", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 3s
      retries: 3
      start_period: 60s
```

## 🚀 Despliegue

### Descargar Imagen del Registry

```bash
# Autenticarse en GHCR
echo $GITHUB_TOKEN | docker login ghcr.io -u USERNAME --password-stdin

# Descargar la imagen
docker pull ghcr.io/tu-usuario/core-backend:latest

# O una versión específica
docker pull ghcr.io/tu-usuario/core-backend:v1.0.0
```

### Kubernetes

Ejemplo de deployment básico:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: core-backend
spec:
  replicas: 3
  selector:
    matchLabels:
      app: core-backend
  template:
    metadata:
      labels:
        app: core-backend
    spec:
      containers:
      - name: core-backend
        image: ghcr.io/tu-usuario/core-backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: SPRING_DATASOURCE_URL
          valueFrom:
            secretKeyRef:
              name: db-secret
              key: url
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8080
          initialDelaySeconds: 60
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 5
```

## 🔍 Monitoreo del Pipeline

### Ver el Estado

1. Ve a la pestaña "Actions" en GitHub
2. Selecciona el workflow que quieres ver
3. Revisa los logs de cada job

### Artefactos Generados

El pipeline genera y almacena:
- 📦 JAR de la aplicación (7 días)
- 📊 Reportes de tests
- 📈 Reportes de cobertura de código
- 🐳 Imagen Docker en GHCR

### Reporte de Cobertura

Los reportes de cobertura están disponibles en:
- Artefacto "coverage-report" en GitHub Actions
- Localmente: `build/reports/jacoco/test/html/index.html`

## 🔧 Personalización

### Cambiar el Registry

Para usar Docker Hub en lugar de GHCR:

```yaml
env:
  REGISTRY: docker.io
  IMAGE_NAME: tu-usuario/core-backend
```

Y añade secrets en GitHub:
- `DOCKERHUB_USERNAME`
- `DOCKERHUB_TOKEN`

### Multi-arquitectura

El workflow principal ya construye para:
- `linux/amd64` (Intel/AMD)
- `linux/arm64` (ARM, Apple Silicon)

### Variables de Build

Puedes personalizar el build modificando el Dockerfile:

```dockerfile
ENV JAVA_OPTS="-Xmx1g -Xms512m"
ENV SPRING_PROFILES_ACTIVE="prod"
```

## 📝 Notas

- El Dockerfile usa construcción multi-stage para optimizar el tamaño
- La imagen final usa `eclipse-temurin:21-jre-alpine` (más ligera)
- Se ejecuta con usuario no privilegiado para mayor seguridad
- Incluye health check integrado
- Usa caché de GitHub Actions para acelerar builds

## 🆘 Troubleshooting

### Error: "Permission denied"

Asegúrate de que los permisos de workflow están configurados correctamente en GitHub.

### Error al push de imagen

Verifica que el paquete GHCR tenga visibilidad correcta:
1. Ve a los paquetes del repositorio
2. Asegúrate de que el paquete sea público o tengas permisos

### Tests fallan en CI

Los tests requieren PostgreSQL. El workflow ya lo configura como service, pero verifica las variables de entorno.

## 📚 Referencias

- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Docker Build Push Action](https://github.com/docker/build-push-action)
- [GitHub Container Registry](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-container-registry)

