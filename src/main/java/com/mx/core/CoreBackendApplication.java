package com.mx.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Aplicación principal de Core Backend.
 *
 * <p>Core Backend es un proyecto base que implementa arquitectura hexagonal (Ports & Adapters)
 * con las siguientes características principales:
 *
 * <ul>
 *   <li><b>Arquitectura Hexagonal:</b> Separación clara entre Domain, Application, Infrastructure e Interfaces</li>
 *   <li><b>Seguridad JWT:</b> Autenticación con Access Tokens (15 min) y Refresh Tokens (30 días)</li>
 *   <li><b>RBAC:</b> Control de acceso basado en roles con permisos granulares</li>
 *   <li><b>Lotería:</b> Scraping y análisis de Melate, Revancha y Revanchita</li>
 *   <li><b>Rate Limiting:</b> Protección contra ataques de fuerza bruta y DDoS</li>
 *   <li><b>Observabilidad:</b> Logging estructurado con MDC (correlation ID, request ID, user ID)</li>
 *   <li><b>Testing:</b> Cobertura >90% con unit tests, integration tests y BDD con Cucumber</li>
 *   <li><b>Base de Datos:</b> PostgreSQL 16 con Flyway para migraciones versionadas</li>
 *   <li><b>API Documentation:</b> OpenAPI 3.0 con Swagger UI</li>
 * </ul>
 *
 * <p><b>Estructura de Capas:</b>
 * <pre>
 * ┌─────────────────────────────────────────────────────────────┐
 * │  Interfaces (Adapters Primarios - Entrada)                 │
 * │  • REST Controllers                                         │
 * │  • Filtros (JWT, CORS, Rate Limit, Logging)                │
 * │  • DTOs Request/Response                                    │
 * │  • Exception Handlers                                       │
 * ├─────────────────────────────────────────────────────────────┤
 * │  Application (Casos de Uso)                                 │
 * │  • Services (AuthService, UserService, RoleService)        │
 * │  • Ports (In: Use Cases, Out: Repository/External)         │
 * │  • Commands & DTOs                                          │
 * ├─────────────────────────────────────────────────────────────┤
 * │  Domain (Lógica de Negocio)                                │
 * │  • Entities (User, Role, RefreshToken)                     │
 * │  • Value Objects                                            │
 * │  • Domain Exceptions                                        │
 * ├─────────────────────────────────────────────────────────────┤
 * │  Infrastructure (Adapters Secundarios - Salida)            │
 * │  • JPA Repositories                                         │
 * │  • Adapters (UserRepositoryAdapter, etc.)                  │
 * │  • Security (BCrypt, JWT)                                   │
 * │  • Configuration                                            │
 * └─────────────────────────────────────────────────────────────┘
 * </pre>
 *
 * <p><b>Endpoints Principales:</b>
 * <ul>
 *   <li><code>POST /api/v1/auth/login</code> - Autenticación con usuario/contraseña</li>
 *   <li><code>POST /api/v1/auth/refresh</code> - Renovar access token con refresh token</li>
 *   <li><code>POST /api/v1/auth/logout</code> - Cerrar sesión e invalidar refresh token</li>
 *   <li><code>GET /api/v1/users</code> - Listar usuarios (requiere ADMIN)</li>
 *   <li><code>GET /api/v1/roles</code> - Listar roles (requiere ADMIN)</li>
 *   <li><code>POST /api/v1/lottery/sync/all</code> - Sincronizar sorteos (requiere ADMIN)</li>
 *   <li><code>GET /api/v1/lottery/analysis/{game}/hot-numbers</code> - Números calientes</li>
 *   <li><code>GET /swagger-ui.html</code> - Documentación interactiva de API</li>
 * </ul>
 *
 * <p><b>Configuración por Ambiente:</b>
 * <ul>
 *   <li><b>Desarrollo:</b> <code>--spring.profiles.active=dev</code> (Seeds automáticos, logs DEBUG)</li>
 *   <li><b>Staging:</b> <code>--spring.profiles.active=staging</code></li>
 *   <li><b>Producción:</b> <code>--spring.profiles.active=prod</code> (Sin seeds, logs INFO)</li>
 * </ul>
 *
 * <p><b>Variables de Entorno Críticas:</b>
 * <ul>
 *   <li><code>DB_URL</code> - JDBC URL de PostgreSQL (default: jdbc:postgresql://localhost:5432/core)</li>
 *   <li><code>JWT_SECRET</code> - Secreto para firmar JWT (CAMBIAR EN PRODUCCIÓN)</li>
 *   <li><code>CORS_ALLOWED_ORIGINS</code> - Orígenes permitidos para CORS</li>
 * </ul>
 *
 * <p><b>Ejecución:</b>
 * <pre>
 * # Desarrollo
 * ./gradlew bootRun --args='--spring.profiles.active=dev'
 *
 * # Producción
 * java -jar core-backend.jar --spring.profiles.active=prod
 * </pre>
 *
 * @author Core Team
 * @version 1.0.0
 * @since 1.0.0
 * @see <a href="https://github.com/your-org/core-backend">GitHub Repository</a>
 * @see <a href="README.md">README.md</a> Para documentación completa
 * @see <a href="ARCHITECTURE_REVIEW.md">ARCHITECTURE_REVIEW.md</a> Para análisis de arquitectura
 */
@SpringBootApplication(scanBasePackages = "com.mx.core")
@EnableAspectJAutoProxy
public class CoreBackendApplication {

	/**
	 * Punto de entrada de la aplicación Spring Boot.
	 *
	 * <p>Inicializa el contexto de Spring, configura los beans necesarios y arranca
	 * el servidor web embebido (Tomcat por defecto en puerto 8080).
	 *
	 * <p><b>Proceso de Inicialización:</b>
	 * <ol>
	 *   <li>Carga configuración desde application.yml y variables de entorno</li>
	 *   <li>Ejecuta migraciones de Flyway (si flyway.enabled=true)</li>
	 *   <li>Inicializa contexto de Spring y beans</li>
	 *   <li>Configura filtros de seguridad (CorrelationId → Logging → RateLimit → JWT)</li>
	 *   <li>Ejecuta DevSeedRunner si perfil=dev</li>
	 *   <li>Arranca servidor web y expone endpoints REST</li>
	 * </ol>
	 *
	 * @param args argumentos de línea de comandos (ej: --spring.profiles.active=dev)
	 */
	public static void main(String[] args) {
		SpringApplication.run(CoreBackendApplication.class, args);
	}

}
