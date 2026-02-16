package com.mx.core.application.service.cache;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.mx.core.application.port.in.CreateRoleCommand;
import com.mx.core.application.port.in.UpdateRoleCommand;
import com.mx.core.application.port.out.RoleRepositoryPort;
import com.mx.core.application.service.role.RoleService;
import com.mx.core.domain.model.Role;
import com.mx.core.infrastructure.config.CacheConfig;

@ExtendWith({SpringExtension.class, MockitoExtension.class})
@SpringBootTest(classes = {CacheIntegrationTest.TestConfig.class})
class CacheIntegrationTest {

    @Autowired
    private RoleService roleService;

    @Mock
    private RoleRepositoryPort roleRepository;

    @Autowired
    private CacheManager cacheManager;
    
    @Configuration
    @EnableCaching
    static class TestConfig {
        @Bean
        public CacheManager cacheManager() {
            CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                CacheConfig.ROLES_CACHE,
                CacheConfig.ROLE_BY_ID_CACHE,
                CacheConfig.USER_ROLES_CACHE
            );
            cacheManager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(30))
                .maximumSize(1000)
                .recordStats());
            return cacheManager;
        }
        
        @Bean
        public RoleService roleService(RoleRepositoryPort roleRepository) {
            return new RoleService(roleRepository);
        }
    }

    private Role testRole;
    private UUID testRoleId;

    @BeforeEach
    void setUp() {
        // Limpiar cachés antes de cada test
        cacheManager.getCacheNames().forEach(cacheName ->
            cacheManager.getCache(cacheName).clear()
        );

        testRoleId = UUID.randomUUID();
        testRole = new Role(
            testRoleId,
            "ADMIN",
            "Administrator role",
            Set.of("users:read", "users:write")
        );
    }

    @Test
    void shouldCacheRoleById() {
        // Given
        when(roleRepository.findById(testRoleId))
            .thenReturn(Optional.of(testRole));

        // When - Primera llamada
        Role role1 = roleService.getById(testRoleId);
        
        // Then - Segunda llamada debe venir del caché
        Role role2 = roleService.getById(testRoleId);
        Role role3 = roleService.getById(testRoleId);

        // Verify - Solo se llamó una vez al repositorio
        verify(roleRepository, times(1)).findById(testRoleId);
        
        assertThat(role1).isEqualTo(testRole);
        assertThat(role2).isEqualTo(testRole);
        assertThat(role3).isEqualTo(testRole);
    }

    @Test
    void shouldCacheRolesList() {
        // Given
        List<Role> roles = List.of(testRole);
        when(roleRepository.findAll()).thenReturn(roles);

        // When - Múltiples llamadas
        List<Role> result1 = roleService.list();
        List<Role> result2 = roleService.list();
        List<Role> result3 = roleService.list();

        // Then - Solo se llamó una vez al repositorio
        verify(roleRepository, times(1)).findAll();
        
        assertThat(result1).hasSize(1);
        assertThat(result2).hasSize(1);
        assertThat(result3).hasSize(1);
    }

    @Test
    void shouldEvictCacheOnCreate() {
        // Given
        when(roleRepository.existsByName(any())).thenReturn(false);
        when(roleRepository.save(any())).thenReturn(testRole);
        when(roleRepository.findAll()).thenReturn(List.of(testRole));

        // When - Cachear lista
        roleService.list();
        verify(roleRepository, times(1)).findAll();

        // Then - Crear nuevo rol debe invalidar caché
        CreateRoleCommand command = new CreateRoleCommand(
            "NEW_ROLE",
            "New role",
            Set.of("test:read")
        );
        roleService.create(command);

        // Siguiente llamada debe ir al repositorio
        roleService.list();
        verify(roleRepository, times(2)).findAll();
    }

    @Test
    void shouldEvictCacheOnUpdate() {
        // Given
        when(roleRepository.findById(testRoleId))
            .thenReturn(Optional.of(testRole));
        when(roleRepository.save(any())).thenReturn(testRole);
        when(roleRepository.findAll()).thenReturn(List.of(testRole));

        // When - Cachear role y lista
        roleService.getById(testRoleId);
        roleService.list();
        
        verify(roleRepository, times(1)).findById(testRoleId);
        verify(roleRepository, times(1)).findAll();

        // Then - Update debe invalidar caché
        UpdateRoleCommand command = new UpdateRoleCommand(
            "Updated description",
            Set.of("test:read", "test:write")
        );
        roleService.update(testRoleId, command);

        // Siguientes llamadas deben ir al repositorio
        roleService.getById(testRoleId);
        roleService.list();
        
        verify(roleRepository, times(2)).findById(testRoleId);
        verify(roleRepository, times(2)).findAll();
    }

    @Test
    void shouldEvictCacheOnDelete() {
        // Given
        when(roleRepository.findById(testRoleId))
            .thenReturn(Optional.of(testRole));
        when(roleRepository.findAll()).thenReturn(List.of(testRole));
        doNothing().when(roleRepository).deleteById(testRoleId);

        // When - Cachear role y lista
        roleService.getById(testRoleId);
        roleService.list();
        
        verify(roleRepository, times(1)).findById(testRoleId);
        verify(roleRepository, times(1)).findAll();

        // Then - Delete debe invalidar caché
        roleService.delete(testRoleId);

        // Siguiente llamada a list debe ir al repositorio
        when(roleRepository.findAll()).thenReturn(List.of());
        roleService.list();
        
        verify(roleRepository, times(2)).findAll();
    }

    @Test
    void shouldCacheIndependentlyByKey() {
        // Given
        UUID roleId1 = UUID.randomUUID();
        UUID roleId2 = UUID.randomUUID();
        
        Role role1 = new Role(roleId1, "ADMIN", "Admin", Set.of());
        Role role2 = new Role(roleId2, "USER", "User", Set.of());
        
        when(roleRepository.findById(roleId1)).thenReturn(Optional.of(role1));
        when(roleRepository.findById(roleId2)).thenReturn(Optional.of(role2));

        // When
        roleService.getById(roleId1);
        roleService.getById(roleId1);
        roleService.getById(roleId2);
        roleService.getById(roleId2);

        // Then - Cada ID se cachea independientemente
        verify(roleRepository, times(1)).findById(roleId1);
        verify(roleRepository, times(1)).findById(roleId2);
    }

    @Test
    void shouldVerifyCacheManagerConfiguration() {
        // Verificar que los cachés están configurados
        assertThat(cacheManager.getCacheNames()).contains(
            CacheConfig.ROLES_CACHE,
            CacheConfig.ROLE_BY_ID_CACHE,
            CacheConfig.USER_ROLES_CACHE
        );

        // Verificar que los cachés están vacíos inicialmente
        assertThat(cacheManager.getCache(CacheConfig.ROLES_CACHE)).isNotNull();
        assertThat(cacheManager.getCache(CacheConfig.ROLE_BY_ID_CACHE)).isNotNull();
    }
}
