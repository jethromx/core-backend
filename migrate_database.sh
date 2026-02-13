#!/bin/bash
# Script para aplicar migraciones de Flyway manualmente
# Usage: ./migrate_database.sh

set -e

echo "🔄 Aplicando migraciones de base de datos..."
echo ""

# Directorio de migraciones
MIGRATIONS_DIR="src/main/resources/db/migration"

# Verificar que el contenedor de PostgreSQL esté corriendo
if ! docker compose ps postgres | grep -q "Up"; then
    echo "❌ Error: El contenedor de PostgreSQL no está corriendo"
    echo "   Ejecuta: docker compose up -d postgres"
    exit 1
fi

# Aplicar cada migración
for file in "$MIGRATIONS_DIR"/*.sql; do
    if [ -f "$file" ]; then
        filename=$(basename "$file")
        echo "📄 Aplicando: $filename"
        docker compose exec -T postgres psql -U core -d core < "$file"
        if [ $? -eq 0 ]; then
            echo "   ✅ Migración aplicada exitosamente"
        else
            echo "   ❌ Error aplicando migración"
            exit 1
        fi
        echo ""
    fi
done

echo "✅ Todas las migraciones aplicadas exitosamente"
echo ""
echo "💡 Nota: Si usas Flyway automático en Spring Boot, asegúrate de crear"
echo "   la tabla flyway_schema_history manualmente para trackear migraciones."
