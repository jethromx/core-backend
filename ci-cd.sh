#!/bin/bash

# Script helper para CI/CD y Docker
# Autor: Core Backend Team
# Descripción: Facilita tareas comunes de CI/CD

set -e

# Colores
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Funciones helper
info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Verificar comando
check_command() {
    if ! command -v $1 &> /dev/null; then
        error "$1 no está instalado"
        exit 1
    fi
}

# Función: Build local
build_local() {
    info "Compilando proyecto localmente..."
    ./gradlew clean build -x test
    info "✅ Compilación exitosa"
}

# Función: Ejecutar tests
run_tests() {
    info "Ejecutando tests..."
    ./gradlew test
    info "✅ Tests completados"
}

# Función: Generar reporte de cobertura
coverage_report() {
    info "Generando reporte de cobertura..."
    ./gradlew jacocoTestReport
    info "✅ Reporte generado en: build/reports/jacoco/test/html/index.html"

    if [[ "$OSTYPE" == "darwin"* ]]; then
        open build/reports/jacoco/test/html/index.html
    fi
}

# Función: Build Docker
build_docker() {
    check_command docker

    local tag="${1:-latest}"
    info "Construyendo imagen Docker con tag: $tag"

    docker build -t core-backend:$tag .
    info "✅ Imagen Docker construida: core-backend:$tag"
}

# Función: Ejecutar Docker local
run_docker() {
    check_command docker

    local tag="${1:-latest}"
    info "Ejecutando contenedor Docker..."

    # Verificar si .env existe
    if [ ! -f .env ]; then
        warn "Archivo .env no encontrado. Creando desde .env.example..."
        if [ -f .env.example ]; then
            cp .env.example .env
            warn "⚠️  Edita .env con tus valores antes de continuar"
            exit 1
        else
            error "No se encontró .env.example"
            exit 1
        fi
    fi

    docker run -d \
        --name core-backend \
        -p 8080:8080 \
        --env-file .env \
        core-backend:$tag

    info "✅ Contenedor ejecutándose en http://localhost:8080"
    info "📝 Ver logs: docker logs -f core-backend"
}

# Función: Stop Docker
stop_docker() {
    check_command docker

    info "Deteniendo contenedor..."
    docker stop core-backend 2>/dev/null || true
    docker rm core-backend 2>/dev/null || true
    info "✅ Contenedor detenido"
}

# Función: Simular pipeline CI/CD
simulate_ci() {
    info "🚀 Simulando pipeline CI/CD completo..."
    echo ""

    info "📋 Paso 1/4: Ejecutando tests..."
    ./gradlew test --no-daemon || { error "Tests fallaron"; exit 1; }
    echo ""

    info "📋 Paso 2/4: Generando reporte de cobertura..."
    ./gradlew jacocoTestReport --no-daemon
    echo ""

    info "📋 Paso 3/4: Compilando aplicación..."
    ./gradlew bootJar --no-daemon -x test || { error "Build falló"; exit 1; }
    echo ""

    info "📋 Paso 4/4: Construyendo imagen Docker..."
    check_command docker
    docker build -t core-backend:ci-test . || { error "Docker build falló"; exit 1; }
    echo ""

    info "✅ Pipeline CI/CD simulado exitosamente"
    info "📦 Imagen disponible: core-backend:ci-test"
}

# Función: Crear release
create_release() {
    local version=$1

    if [ -z "$version" ]; then
        error "Uso: $0 release <version>"
        error "Ejemplo: $0 release 1.0.1"
        exit 1
    fi

    # Verificar formato semver
    if ! [[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
        error "Versión debe seguir formato semver: X.Y.Z"
        exit 1
    fi

    info "Creando release v$version..."

    # Verificar rama actual
    current_branch=$(git branch --show-current)
    if [ "$current_branch" != "main" ]; then
        warn "No estás en rama main (actual: $current_branch)"
        read -p "¿Continuar de todos modos? (y/N): " confirm
        if [[ ! "$confirm" =~ ^[Yy]$ ]]; then
            exit 0
        fi
    fi

    # Crear tag
    git tag -a "v$version" -m "Release version $version"
    info "✅ Tag v$version creado"

    # Push tag
    info "Subiendo tag a GitHub..."
    git push origin "v$version"

    info "✅ Release v$version creado"
    info "🚀 El pipeline de GitHub Actions comenzará automáticamente"
    info "📦 La imagen estará disponible en: ghcr.io/<owner>/core-backend:$version"
}

# Función: Ver logs del pipeline
view_workflow() {
    info "Abriendo workflows en GitHub..."

    # Obtener remote URL
    remote_url=$(git config --get remote.origin.url)
    repo_url=$(echo $remote_url | sed -e 's/git@github.com:/https:\/\/github.com\//' -e 's/\.git$//')

    if [[ "$OSTYPE" == "darwin"* ]]; then
        open "$repo_url/actions"
    elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
        xdg-open "$repo_url/actions"
    else
        info "Visita: $repo_url/actions"
    fi
}

# Función: Mostrar ayuda
show_help() {
    cat << EOF
🚀 Core Backend - CI/CD Helper Script

Uso: $0 <comando> [argumentos]

Comandos disponibles:

  build               Compilar proyecto localmente
  test                Ejecutar tests
  coverage            Generar reporte de cobertura
  docker-build [tag]  Construir imagen Docker (tag por defecto: latest)
  docker-run [tag]    Ejecutar contenedor Docker
  docker-stop         Detener contenedor Docker
  simulate-ci         Simular pipeline CI/CD completo
  release <version>   Crear release (tag git) y disparar pipeline
  workflows           Ver workflows en GitHub Actions
  help                Mostrar esta ayuda

Ejemplos:

  $0 build                    # Compilar proyecto
  $0 test                     # Ejecutar tests
  $0 docker-build 1.0.0       # Build Docker con tag específico
  $0 simulate-ci              # Simular CI/CD completo
  $0 release 1.0.1            # Crear release v1.0.1

Para más información: docs/CI_CD_PIPELINE.md

EOF
}

# Main
case "$1" in
    build)
        build_local
        ;;
    test)
        run_tests
        ;;
    coverage)
        coverage_report
        ;;
    docker-build)
        build_docker "$2"
        ;;
    docker-run)
        run_docker "$2"
        ;;
    docker-stop)
        stop_docker
        ;;
    simulate-ci)
        simulate_ci
        ;;
    release)
        create_release "$2"
        ;;
    workflows)
        view_workflow
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        error "Comando desconocido: $1"
        echo ""
        show_help
        exit 1
        ;;
esac

