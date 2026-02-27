#!/bin/bash

# Script de utilidad para gestionar Docker en el proyecto Core Backend
# Uso: ./docker.sh [comando]

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Funciones de ayuda
print_info() {
    echo -e "${BLUE}ℹ️  $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

print_header() {
    echo -e "${BLUE}================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}================================${NC}"
}

# Verificar si Docker está instalado
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker no está instalado. Instálalo desde https://docker.com"
        exit 1
    fi

    if ! docker info &> /dev/null; then
        print_error "Docker no está ejecutándose. Inicia Docker Desktop."
        exit 1
    fi

    print_success "Docker está disponible"
}

# Construir imagen
build() {
    print_header "Construyendo imagen Docker"
    check_docker

    print_info "Compilando con Gradle..."
    ./gradlew clean bootJar -x test

    print_info "Construyendo imagen Docker..."
    docker build -t core-backend:local .

    print_success "Imagen construida: core-backend:local"

    # Mostrar tamaño de la imagen
    docker images | grep core-backend | grep local
}

# Construir sin caché
build_no_cache() {
    print_header "Construyendo imagen Docker (sin caché)"
    check_docker

    print_info "Compilando con Gradle..."
    ./gradlew clean bootJar -x test

    print_info "Construyendo imagen Docker sin caché..."
    docker build --no-cache -t core-backend:local .

    print_success "Imagen construida: core-backend:local"
}

# Ejecutar solo la base de datos
run_db() {
    print_header "Iniciando PostgreSQL"
    check_docker

    docker-compose up -d postgres

    print_info "Esperando a que PostgreSQL esté listo..."
    sleep 5

    print_success "PostgreSQL está ejecutándose en localhost:5432"
    print_info "Credenciales: core / core / core"
}

# Ejecutar todo (DB + Backend)
run_all() {
    print_header "Iniciando todos los servicios"
    check_docker

    docker-compose up -d

    print_info "Esperando a que los servicios estén listos..."
    sleep 10

    print_success "Servicios iniciados:"
    print_info "  PostgreSQL: localhost:5432"
    print_info "  Backend: http://localhost:8080"
    print_info "  Health: http://localhost:8080/actuator/health"
    print_info "  API Docs: http://localhost:8080/swagger-ui.html"
}

# Ver logs
logs() {
    print_header "Logs de servicios"
    check_docker

    if [ -z "$1" ]; then
        docker-compose logs -f
    else
        docker-compose logs -f "$1"
    fi
}

# Detener servicios
stop() {
    print_header "Deteniendo servicios"
    check_docker

    docker-compose down

    print_success "Servicios detenidos"
}

# Limpiar todo (contenedores, imágenes, volúmenes)
clean() {
    print_header "Limpiando recursos Docker"
    check_docker

    print_warning "Esto eliminará contenedores, imágenes y volúmenes"
    read -p "¿Continuar? (y/N): " -n 1 -r
    echo

    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        print_info "Operación cancelada"
        exit 0
    fi

    docker-compose down -v
    docker rmi core-backend:local 2>/dev/null || true

    print_success "Recursos limpiados"
}

# Ver estado de servicios
status() {
    print_header "Estado de servicios"
    check_docker

    docker-compose ps

    echo ""
    print_info "Para ver logs: ./docker.sh logs"
}

# Shell en el contenedor
shell() {
    print_header "Abriendo shell en contenedor"
    check_docker

    SERVICE=${1:-backend}

    if [ "$(docker-compose ps -q $SERVICE)" == "" ]; then
        print_error "Servicio $SERVICE no está ejecutándose"
        print_info "Ejecuta: ./docker.sh run-all"
        exit 1
    fi

    docker-compose exec $SERVICE sh
}

# Ejecutar tests en Docker
test() {
    print_header "Ejecutando tests"
    check_docker

    docker-compose up -d postgres

    print_info "Esperando a que PostgreSQL esté listo..."
    sleep 5

    print_info "Ejecutando tests..."
    ./gradlew test

    print_success "Tests completados"
}

# Push a registry
push() {
    print_header "Push a Container Registry"

    REGISTRY=${1:-ghcr.io}
    IMAGE_NAME=${2}

    if [ -z "$IMAGE_NAME" ]; then
        print_error "Uso: ./docker.sh push [registry] [image-name]"
        print_info "Ejemplo: ./docker.sh push ghcr.io usuario/core-backend"
        exit 1
    fi

    print_info "Etiquetando imagen..."
    docker tag core-backend:local "$REGISTRY/$IMAGE_NAME:latest"

    print_info "Pushing a $REGISTRY..."
    docker push "$REGISTRY/$IMAGE_NAME:latest"

    print_success "Imagen publicada: $REGISTRY/$IMAGE_NAME:latest"
}

# Mostrar ayuda
show_help() {
    cat << EOF
🐳 Script de gestión Docker - Core Backend

Uso: ./docker.sh [comando]

Comandos disponibles:

  build           Construir imagen Docker
  build-nc        Construir imagen sin caché
  run-db          Iniciar solo PostgreSQL
  run-all         Iniciar todos los servicios (DB + Backend)
  logs [service]  Ver logs (omitir service para ver todos)
  stop            Detener todos los servicios
  clean           Limpiar contenedores, imágenes y volúmenes
  status          Ver estado de servicios
  shell [service] Abrir shell en contenedor (default: backend)
  test            Ejecutar tests con Docker
  push [registry] [image] Push imagen a registry
  help            Mostrar esta ayuda

Ejemplos:

  ./docker.sh build              # Construir imagen
  ./docker.sh run-all            # Iniciar todo
  ./docker.sh logs backend       # Ver logs del backend
  ./docker.sh shell              # Shell en backend
  ./docker.sh shell postgres     # Shell en PostgreSQL
  ./docker.sh stop               # Detener servicios
  ./docker.sh clean              # Limpiar todo

Más información:
  docs/DOCKER_CI_CD.md

EOF
}

# Main
case "${1:-help}" in
    build)
        build
        ;;
    build-nc|build-no-cache)
        build_no_cache
        ;;
    run-db|db)
        run_db
        ;;
    run-all|run|up)
        run_all
        ;;
    logs)
        logs "$2"
        ;;
    stop|down)
        stop
        ;;
    clean)
        clean
        ;;
    status|ps)
        status
        ;;
    shell|sh)
        shell "$2"
        ;;
    test)
        test
        ;;
    push)
        push "$2" "$3"
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        print_error "Comando desconocido: $1"
        echo ""
        show_help
        exit 1
        ;;
esac

