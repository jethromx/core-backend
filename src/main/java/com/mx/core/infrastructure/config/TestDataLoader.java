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

            // Crear usuario de prueba si no existe
            if (!userRepository.findByEmail("test@example.com").isPresent()) {
                log.info("Creating test user...");
                UserEntity testUser = UserEntity.builder()
                        .email("test@example.com")
                        .passwordHash(passwordEncoder.encode("Test123!"))
                        .firstName("Test")
                        .lastName("User")
                        .status("ACTIVE")
                        .createdAt(Instant.now())
                        .roles(Set.of(userRole))
                        .build();
                userRepository.save(testUser);
                log.info("✅ Test user created: test@example.com / Test123!");
            } else {
                log.info("Test user already exists");
            }

            // Crear usuario admin si no existe
            if (!userRepository.findByEmail("admin@example.com").isPresent()) {
                log.info("Creating admin user...");
                UserEntity adminUser = UserEntity.builder()
                        .email("admin@example.com")
                        .passwordHash(passwordEncoder.encode("Admin123!"))
                        .firstName("Admin")
                        .lastName("User")
                        .status("INACTIVE")
                        .createdAt(Instant.now())
                        .roles(Set.of(userRole, adminRole))
                        .build();
                userRepository.save(adminUser);
                log.info("✅ Admin user created: admin@example.com / Admin123!");
            } else {
                log.info("Admin user already exists");
            }

            log.info("🎉 Test data loaded successfully!");
        };
    }
}
