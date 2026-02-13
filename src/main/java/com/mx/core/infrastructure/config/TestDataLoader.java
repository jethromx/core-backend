package com.mx.core.infrastructure.config;

import java.time.Instant;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mx.core.infrastructure.persistence.jpa.entity.RoleEntity;
import com.mx.core.infrastructure.persistence.jpa.entity.UserEntity;
import com.mx.core.infrastructure.persistence.jpa.repository.RoleJpaRepository;
import com.mx.core.infrastructure.persistence.jpa.repository.UserJpaRepository;

@Configuration
@Profile("dev") // Solo se ejecuta en el perfil dev
public class TestDataLoader {

    private static final Logger log = LoggerFactory.getLogger(TestDataLoader.class);

    @Bean
    CommandLineRunner initTestData(
            UserJpaRepository userRepository,
            RoleJpaRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            log.info("🔧 Loading test data...");

            // Crear roles si no existen
            RoleEntity userRole = roleRepository.findByName("USER")
                    .orElseGet(() -> {
                        log.info("Creating USER role...");
                        return roleRepository.save(RoleEntity.builder()
                                .name("USER")
                                .description("Regular user role")
                                .build());
                    });

            RoleEntity adminRole = roleRepository.findByName("ADMIN")
                    .orElseGet(() -> {
                        log.info("Creating ADMIN role...");
                        return roleRepository.save(RoleEntity.builder()
                                .name("ADMIN")
                                .description("Administrator role")
                                .build());
                    });

            // Crear usuario de prueba/admin si no existe (test@example.com)
            if (!userRepository.findByEmail("test@example.com").isPresent()) {
                log.info("Creating test/admin user...");
                UserEntity testUser = UserEntity.builder()
                        .email("test@example.com")
                        .passwordHash(passwordEncoder.encode("Test123!"))
                        .firstName("Test")
                        .lastName("Admin")
                        .status("ACTIVE")
                        .createdAt(Instant.now())
                        .roles(Set.of(userRole, adminRole))  // Admin y User roles
                        .build();
                userRepository.save(testUser);
                log.info("✅ Test/Admin user created: test@example.com / Test123!");
            } else {
                log.info("Test/Admin user already exists");
            }

            // Crear usuario admin alternativo si no existe (admin@local.dev)
            if (!userRepository.findByEmail("admin@local.dev").isPresent()) {
                log.info("Creating admin@local.dev user...");
                UserEntity adminUser = UserEntity.builder()
                        .email("admin@local.dev")
                        .passwordHash(passwordEncoder.encode("Admin123!"))
                        .firstName("Admin")
                        .lastName("Local")
                        .status("ACTIVE")
                        .createdAt(Instant.now())
                        .roles(Set.of(userRole, adminRole))
                        .build();
                userRepository.save(adminUser);
                log.info("✅ Admin user created: admin@local.dev / Admin123!");
            } else {
                log.info("Admin user already exists");
            }

            log.info("🎉 Test data loaded successfully!");
        };
    }
}
