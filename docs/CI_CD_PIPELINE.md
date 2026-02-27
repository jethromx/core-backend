# 🚀 Pipeline CI/CD - GitHub Actions

## Descripción

El proyecto cuenta con un pipeline completo de CI/CD implementado con GitHub Actions que automatiza:
- ✅ Ejecución de tests
- ✅ Compilación del proyecto
- ✅ Generación de imagen Docker
- ✅ Publicación en GitHub Container Registry (GHCR)
- ✅ Despliegue automático (staging/production)

---

## 📋 Estructura del Pipeline

El pipeline está dividido en 3 jobs principales:

### 1. **Test** 🧪
- Ejecuta todos los tests unitarios y de integración
- Genera reporte de cobertura con JaCoCo
- Usa PostgreSQL como servicio para tests de integración
- Sube artefactos de resultados de tests

### 2. **Build** 🏗️
- Compila el proyecto con Gradle
- Genera el JAR ejecutable
- Valida que la compilación es exitosa
- Sube el JAR como artefacto

### 3. **Docker** 🐳
- Construye imagen Docker multi-arquitectura (amd64/arm64)
- Publica en GitHub Container Registry (ghcr.io)
- Genera tags semánticos automáticamente
- Crea attestation de build provenance

---

## 🔄 Triggers del Pipeline

### Push a Branches
```yaml
on:
  push:
    branches:
      - main      # Despliegue a producción
      - develop   # Despliegue a staging
```

### Pull Requests
```yaml
on:
  pull_request:
    branches:
      - main
      - develop
```

### Tags (Releases)
```yaml
on:
  push:
    tags:
      - 'v*'    # Ejemplo: v1.0.0, v1.1.0
```

---

## 🏷️ Estrategia de Tags Docker

El pipeline genera automáticamente múltiples tags para la imagen Docker:

| Tipo | Ejemplo | Cuándo |
|------|---------|--------|
| **Branch** | `main`, `develop` | Push a rama |
| **Pull Request** | `pr-123` | PR abierto |
| **Semantic Version** | `1.0.0` | Tag git v1.0.0 |
| **Major.Minor** | `1.0` | Tag git v1.0.x |
| **Major** | `1` | Tag git v1.x.x |
| **SHA** | `main-abc1234` | Commit específico |
| **Latest** | `latest` | Branch por defecto (main) |

### Ejemplo de Tags Generados

Para un tag `v1.2.3` en rama `main`:
```
ghcr.io/user/repo:1.2.3
ghcr.io/user/repo:1.2
ghcr.io/user/repo:1
ghcr.io/user/repo:latest
ghcr.io/user/repo:main-abc1234
```

---

## 🐳 Uso de Imágenes Docker

### Pull desde GHCR

```bash
# Última versión
docker pull ghcr.io/<owner>/core-backend:latest

# Versión específica
docker pull ghcr.io/<owner>/core-backend:1.0.0

# Branch develop
docker pull ghcr.io/<owner>/core-backend:develop
```

### Ejecutar Contenedor

```bash
docker run -d \
  -p 8080:8080 \
  -e JWT_SECRET="tu-secret-key" \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://host:5432/db" \
  -e SPRING_DATASOURCE_USERNAME="user" \
  -e SPRING_DATASOURCE_PASSWORD="pass" \
  --name core-backend \
  ghcr.io/<owner>/core-backend:latest
```

### Con Docker Compose

```yaml
version: '3.8'
services:
  app:
    image: ghcr.io/<owner>/core-backend:latest
    ports:
      - "8080:8080"
    environment:
      - JWT_SECRET=${JWT_SECRET}
      - SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/coredb
      - SPRING_DATASOURCE_USERNAME=core
      - SPRING_DATASOURCE_PASSWORD=core123
    depends_on:
      - db
  
  db:
    image: postgres:16
    environment:
      - POSTGRES_DB=coredb
      - POSTGRES_USER=core
      - POSTGRES_PASSWORD=core123
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

---

## 🔐 Configuración Requerida

### GitHub Secrets

El pipeline usa el token `GITHUB_TOKEN` automáticamente para publicar en GHCR.

**No se requieren secrets adicionales** para el pipeline básico.

### Permisos del Repositorio

1. Ve a **Settings → Actions → General**
2. En **Workflow permissions**, selecciona:
   - ✅ Read and write permissions
3. Habilita:
   - ✅ Allow GitHub Actions to create and approve pull requests

### Habilitar GitHub Container Registry

1. Ve a **Settings → Packages**
2. Asegúrate que el paquete sea público o configura acceso

---

## 🚀 Workflow de Desarrollo

### Feature Branch
```bash
git checkout -b feature/nueva-funcionalidad
git add .
git commit -m "feat: agregar nueva funcionalidad"
git push origin feature/nueva-funcionalidad
```
**Pipeline ejecuta:** Tests

### Pull Request a Develop
```bash
# Crear PR en GitHub
```
**Pipeline ejecuta:** Tests + Build + Docker (tag: pr-X)

### Merge a Develop
```bash
git checkout develop
git merge feature/nueva-funcionalidad
git push origin develop
```
**Pipeline ejecuta:** Tests + Build + Docker + Deploy Staging
**Tags generados:** `develop`, `develop-sha`

### Release a Main
```bash
git checkout main
git merge develop
git tag v1.0.0
git push origin main --tags
```
**Pipeline ejecuta:** Tests + Build + Docker + Deploy Production
**Tags generados:** `1.0.0`, `1.0`, `1`, `latest`, `main-sha`

---

## 📊 Artefactos Generados

El pipeline genera y guarda los siguientes artefactos:

| Artefacto | Descripción | Retención |
|-----------|-------------|-----------|
| **test-results** | Resultados de tests en formato JUnit | Por defecto (90 días) |
| **coverage-report** | Reporte HTML de cobertura (JaCoCo) | Por defecto (90 días) |
| **application-jar** | JAR ejecutable compilado | 7 días |
| **docker-image** | Imagen Docker en GHCR | Indefinido |

---

## 🔍 Monitoreo del Pipeline

### Ver Ejecución en GitHub

1. Ve a la pestaña **Actions** en tu repositorio
2. Selecciona el workflow "CI/CD Pipeline"
3. Ver logs detallados de cada job

### Status Badge en README

El README ya incluye el badge de CI/CD:

```markdown
[![CI/CD](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-2088FF?logo=github-actions)](/.github/workflows/ci-cd.yml)
```

---

## 🐛 Troubleshooting

### Error: "Permission denied writing to ghcr.io"

**Solución:**
1. Verifica permisos en Settings → Actions → General
2. Asegúrate que "Write packages" está habilitado

### Error: "Docker build failed"

**Solución:**
1. Verifica que el Dockerfile está en la raíz del proyecto
2. Revisa que la compilación local funciona: `./gradlew bootJar`
3. Prueba build local: `docker build -t test .`

### Tests Fallan en CI pero Pasan Local

**Solución:**
1. Verifica que usas PostgreSQL 16 en CI (service container)
2. Revisa variables de entorno en el workflow
3. Confirma compatibilidad de tests con PostgreSQL

---

## 🎯 Próximos Pasos

### Despliegue Automático

Puedes configurar despliegue automático a:
- **Kubernetes**: Usando `kubectl apply`
- **Docker Swarm**: Usando `docker stack deploy`
- **Cloud Platforms**: AWS ECS, Google Cloud Run, Azure Container Instances
- **VPS**: Usando SSH y docker-compose

### Ejemplo: Despliegue a Kubernetes

```yaml
deploy-production:
  name: Deploy to Production
  needs: docker
  runs-on: ubuntu-latest
  if: startsWith(github.ref, 'refs/tags/v')
  
  steps:
    - name: Checkout code
      uses: actions/checkout@v4
    
    - name: Configure kubectl
      uses: azure/k8s-set-context@v3
      with:
        kubeconfig: ${{ secrets.KUBE_CONFIG }}
    
    - name: Deploy to k8s
      run: |
        kubectl set image deployment/core-backend \
          core-backend=ghcr.io/${{ github.repository }}:${{ github.ref_name }}
        kubectl rollout status deployment/core-backend
```

### Notificaciones

Agregar notificaciones en Slack/Discord cuando el deploy finaliza:

```yaml
- name: Notify Slack
  if: success()
  uses: slackapi/slack-github-action@v1.24.0
  with:
    webhook-url: ${{ secrets.SLACK_WEBHOOK }}
    payload: |
      {
        "text": "✅ Deploy exitoso de ${{ github.ref_name }}"
      }
```

---

## 📝 Mejores Prácticas

1. ✅ **Semantic Versioning**: Usa tags `v1.0.0`, `v1.1.0`, etc.
2. ✅ **Branch Protection**: Requiere PR reviews antes de merge a main
3. ✅ **Tests Obligatorios**: Pipeline debe pasar antes de merge
4. ✅ **Cache de Gradle**: Reduce tiempo de build
5. ✅ **Multi-arch Images**: Soporta amd64 y arm64
6. ✅ **Build Attestation**: Seguridad y trazabilidad

---

## 🔗 Referencias

- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Docker Build Push Action](https://github.com/docker/build-push-action)
- [GitHub Container Registry](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-container-registry)
- [Gradle GitHub Actions](https://docs.gradle.org/current/userguide/github-actions.html)

