package com.mx.core.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mx.core.domain.model.Role;
import com.mx.core.infrastructure.persistence.jpa.entity.RoleEntity;
import com.mx.core.infrastructure.persistence.jpa.repository.RoleJpaRepository;
import com.mx.core.infrastructure.persistence.mapper.RolePersistenceMapper;

class RoleRepositoryAdapterTest {

    private RoleJpaRepository jpaRepository;
    private RolePersistenceMapper mapper;
    private RoleRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(RoleJpaRepository.class);
        mapper = mock(RolePersistenceMapper.class);
        adapter = new RoleRepositoryAdapter(jpaRepository, mapper);
    }

    @Test
    void shouldFindRoleById() {
        // Given
        UUID roleId = UUID.randomUUID();
        RoleEntity entity = new RoleEntity();
        entity.setId(roleId);
        entity.setName("ADMIN");
        
        Role domain = new Role(roleId, "ADMIN", "Admin role", Set.of("read", "write"));

        when(jpaRepository.findById(roleId)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        // When
        Optional<Role> result = adapter.findById(roleId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("ADMIN");
        verify(jpaRepository).findById(roleId);
    }

    @Test
    void shouldReturnEmptyWhenRoleNotFoundById() {
        // Given
        UUID roleId = UUID.randomUUID();
        when(jpaRepository.findById(roleId)).thenReturn(Optional.empty());

        // When
        Optional<Role> result = adapter.findById(roleId);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindRoleByName() {
        // Given
        String roleName = "USER";
        RoleEntity entity = new RoleEntity();
        entity.setName(roleName);
        
        Role domain = new Role(UUID.randomUUID(), roleName, "User role", Set.of("read"));

        when(jpaRepository.findByName(roleName)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        // When
        Optional<Role> result = adapter.findByName(roleName);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo(roleName);
    }

    @Test
    void shouldFindRolesByIds() {
        // Given
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        Set<UUID> ids = Set.of(id1, id2);

        RoleEntity entity1 = new RoleEntity();
        entity1.setId(id1);
        RoleEntity entity2 = new RoleEntity();
        entity2.setId(id2);

        Role role1 = new Role(id1, "USER", "User", Set.of());
        Role role2 = new Role(id2, "ADMIN", "Admin", Set.of());

        when(jpaRepository.findAllById(ids)).thenReturn(List.of(entity1, entity2));
        when(mapper.toDomain(entity1)).thenReturn(role1);
        when(mapper.toDomain(entity2)).thenReturn(role2);

        // When
        List<Role> result = adapter.findByIds(ids);

        // Then
        assertThat(result).hasSize(2);
    }

    @Test
    void shouldCheckIfRoleExistsByName() {
        // Given
        String roleName = "ADMIN";
        when(jpaRepository.existsByName(roleName)).thenReturn(true);

        // When
        boolean exists = adapter.existsByName(roleName);

        // Then
        assertThat(exists).isTrue();
        verify(jpaRepository).existsByName(roleName);
    }

    @Test
    void shouldSaveRole() {
        // Given
        Role domain = new Role(null, "MANAGER", "Manager role", Set.of("read", "write"));
        
        RoleEntity entity = new RoleEntity();
        entity.setName("MANAGER");

        RoleEntity savedEntity = new RoleEntity();
        savedEntity.setId(UUID.randomUUID());
        savedEntity.setName("MANAGER");

        Role savedDomain = new Role(savedEntity.getId(), "MANAGER", "Manager role", Set.of("read", "write"));

        when(mapper.toEntity(domain)).thenReturn(entity);
        when(jpaRepository.save(entity)).thenReturn(savedEntity);
        when(mapper.toDomain(savedEntity)).thenReturn(savedDomain);

        // When
        Role result = adapter.save(domain);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getName()).isEqualTo("MANAGER");
        verify(jpaRepository).save(entity);
    }

    @Test
    void shouldDeleteRoleById() {
        // Given
        UUID roleId = UUID.randomUUID();

        // When
        adapter.deleteById(roleId);

        // Then
        verify(jpaRepository).deleteById(roleId);
    }
}
