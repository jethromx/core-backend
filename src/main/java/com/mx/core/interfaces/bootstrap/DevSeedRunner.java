package com.mx.core.interfaces.bootstrap;

import java.time.Instant;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.mx.core.infrastructure.persistence.jpa.entity.RoleEntity;
import com.mx.core.infrastructure.persistence.jpa.entity.UserEntity;
import com.mx.core.infrastructure.persistence.jpa.repository.RoleJpaRepository;
import com.mx.core.infrastructure.persistence.jpa.repository.UserJpaRepository;

/**
 * Componente que inicializa datos de prueba en el perfil 'dev'.
 * 
 * <p>Este runner se ejecuta SOLO en el perfil 'dev' al iniciar la aplicación y crea:
 * <ul>
 *   <li>Un rol ADMIN con todos los permisos</li>
 *   <li>Un usuario administrador inicial con credenciales configurables</li>
 * </ul>
 * 
 * <p><b>⚠️ IMPORTANTE:</b> Este componente NO debe ejecutarse en producción.
 * Solo se activa cuando el perfil activo es 'dev'.
 * 
 * <p><b>Configuración:</b> Los valores se inyectan desde application-dev.yml:
 * <pre>
 * app.seed:
 *   enabled: true                      # Habilitar/deshabilitar seeds
 *   adminEmail: admin@local.dev        # Email del admin
 *   adminPassword: Admin12345!         # Password del admin
 *   adminFirstName: Admin              # Nombre
 *   adminLastName: Local               # Apellido
 * </pre>
 * 
 * <p><b>Idempotencia:</b> El seed es idempotente:
 * <ul>
 *   <li>Si el rol ADMIN ya existe, lo reutiliza</li>
 *   <li>Si el usuario ya existe (por email), no lo crea nuevamente</li>
 * </ul>
 * 
 * <p><b>Uso:</b>
 * <pre>
 * # Deshabilitar seeds temporalmente
 * export SEED_ENABLED=false
 * ./gradlew bootRun
 * 
 * # Cambiar credenciales del admin
 * export SEED_ADMIN_EMAIL=mi-admin@test.com
 * export SEED_ADMIN_PASSWORD=MiPassword123!
 * ./gradlew bootRun
 * </pre>
 * 
 * <p><b>Arquitectura:</b> Este componente está en 'interfaces.bootstrap' porque es un
 * adaptador de entrada que se ejecuta al arrancar la aplicación (similar a un controller
 * que responde a HTTP, este responde al evento de arranque).
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 * @see CommandLineRunner
 */
@Component
@Profile("dev")
public class DevSeedRunner implements CommandLineRunner {

    private final boolean enabled;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminFirstName;
    private final String adminLastName;

    private final RoleJpaRepository roleRepo;
    private final UserJpaRepository userRepo;
    private final PasswordEncoder encoder;

    public DevSeedRunner(
            @Value("${app.seed.enabled:true}") boolean enabled,
            @Value("${app.seed.adminEmail}") String adminEmail,
            @Value("${app.seed.adminPassword}") String adminPassword,
            @Value("${app.seed.adminFirstName:Admin}") String adminFirstName,
            @Value("${app.seed.adminLastName:Local}") String adminLastName,
            RoleJpaRepository roleRepo,
            UserJpaRepository userRepo,
            PasswordEncoder encoder
    ) {
        this.enabled = enabled;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminFirstName = adminFirstName;
        this.adminLastName = adminLastName;
        this.roleRepo = roleRepo;
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!enabled) return;

        RoleEntity adminRole = roleRepo.findByName("ADMIN")
                .orElseGet(() -> roleRepo.save(RoleEntity.builder()
                        .name("ADMIN")
                        .description("Administrators")
                        .permissionKeys(Set.of("users.read","users.write","roles.read","roles.write"))
                        .build()));

        userRepo.findByEmail(adminEmail).orElseGet(() -> {
            UserEntity u = UserEntity.builder()
                    .email(adminEmail)
                    .passwordHash(encoder.encode(adminPassword))
                    .firstName(adminFirstName)
                    .lastName(adminLastName)
                    .status("ACTIVE")
                    .createdAt(Instant.now())
                    .roles(Set.of(adminRole))
                    .build();
            return userRepo.save(u);
        });
    }
}
