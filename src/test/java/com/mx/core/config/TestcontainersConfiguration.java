package com.mx.core.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Configuración de Testcontainers para tests de integración.
 * 
 * <p>Esta configuración levanta automáticamente un contenedor PostgreSQL
 * durante la ejecución de tests de integración. El contenedor se comparte
 * entre todos los tests (singleton) para mejorar el rendimiento.
 * 
 * <p>Spring Boot 3.1+ detecta automáticamente el @ServiceConnection y
 * configura el datasource para apuntar al contenedor PostgreSQL.
 * 
 * <p><b>Ventajas:</b>
 * <ul>
 *   <li>Tests contra PostgreSQL real (no H2 in-memory)</li>
 *   <li>Migraciones Flyway se ejecutan automáticamente</li>
 *   <li>Validación de esquema JPA/Hibernate funciona correctamente</li>
 *   <li>No requiere PostgreSQL instalado localmente</li>
 *   <li>Contenedor se reutiliza entre tests (mejor performance)</li>
 * </ul>
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    /**
     * Crea y configura el contenedor PostgreSQL para tests.
     * 
     * <p>El contenedor usa la imagen oficial de PostgreSQL 16 (Alpine para ser liviana).
     * La anotación @ServiceConnection permite que Spring Boot configure automáticamente
     * el datasource sin necesidad de propiedades adicionales.
     * 
     * <p><b>Configuración del contenedor:</b>
     * <ul>
     *   <li>Imagen: postgres:16-alpine</li>
     *   <li>Base de datos: testdb</li>
     *   <li>Usuario: test</li>
     *   <li>Password: test</li>
     *   <li>Reusable: true (se comparte entre tests)</li>
     * </ul>
     * 
     * @return Contenedor PostgreSQL configurado y listo para usar
     */
    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"))
                .withDatabaseName("testdb")
                .withUsername("test")
                .withPassword("test");
    }
}
