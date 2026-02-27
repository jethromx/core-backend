# Etapa 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copiar archivos de configuración de Gradle
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Descargar dependencias (esta capa se cachea si no hay cambios en las dependencias)
RUN ./gradlew dependencies --no-daemon || return 0

# Copiar código fuente
COPY src src

# Compilar y construir el JAR
RUN ./gradlew bootJar --no-daemon -x test

# Etapa 2: Runtime
FROM eclipse-temurin:21-jre-alpine

# Crear usuario no privilegiado
RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app

# Copiar el JAR desde la etapa de build
COPY --from=builder /app/build/libs/*.jar app.jar

# Cambiar propietario
RUN chown -R spring:spring /app

# Cambiar a usuario no privilegiado
USER spring:spring

# Exponer puerto
EXPOSE 8080

# Variables de entorno por defecto
ENV JAVA_OPTS="-Xmx512m -Xms256m" \
    SPRING_PROFILES_ACTIVE="prod"

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Ejecutar aplicación
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

