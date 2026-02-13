package com.mx.core.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;
import com.mx.core.infrastructure.persistence.jpa.entity.UserEntity;
import com.mx.core.infrastructure.persistence.jpa.repository.UserJpaRepository;
import com.mx.core.infrastructure.persistence.mapper.UserPersistenceMapper;

class UserRepositoryAdapterTest {

    private UserJpaRepository jpaRepository;
    private UserPersistenceMapper mapper;
    private UserRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(UserJpaRepository.class);
        mapper = mock(UserPersistenceMapper.class);
        adapter = new UserRepositoryAdapter(jpaRepository, mapper);
    }

    @Test
    void shouldFindUserById() {
        // Given
        UUID userId = UUID.randomUUID();
        UserEntity entity = new UserEntity();
        entity.setId(userId);
        entity.setEmail("test@example.com");
        
        User domain = new User(
            userId,
            "test@example.com",
            "hashed",
            "John",
            "Doe",
            UserStatus.ACTIVE,
            new HashSet<>(),
            Instant.now()
        );

        when(jpaRepository.findById(userId)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        // When
        Optional<User> result = adapter.findById(userId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("test@example.com");
        verify(jpaRepository).findById(userId);
    }

    @Test
    void shouldReturnEmptyWhenUserNotFoundById() {
        // Given
        UUID userId = UUID.randomUUID();
        when(jpaRepository.findById(userId)).thenReturn(Optional.empty());

        // When
        Optional<User> result = adapter.findById(userId);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindUserByEmail() {
        // Given
        String email = "test@example.com";
        UserEntity entity = new UserEntity();
        entity.setEmail(email);
        
        User domain = new User(
            UUID.randomUUID(),
            email,
            "hashed",
            "John",
            "Doe",
            UserStatus.ACTIVE,
            new HashSet<>(),
            Instant.now()
        );

        when(jpaRepository.findByEmail(email)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        // When
        Optional<User> result = adapter.findByEmail(email);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo(email);
    }

    @Test
    void shouldCheckIfEmailExists() {
        // Given
        String email = "existing@example.com";
        when(jpaRepository.existsByEmail(email)).thenReturn(true);

        // When
        boolean exists = adapter.existsByEmail(email);

        // Then
        assertThat(exists).isTrue();
        verify(jpaRepository).existsByEmail(email);
    }

    @Test
    void shouldSaveUser() {
        // Given
        User domain = new User(
            null,
            "new@example.com",
            "hashed",
            "Jane",
            "Smith",
            UserStatus.ACTIVE,
            new HashSet<>(),
            Instant.now()
        );

        UserEntity entity = new UserEntity();
        entity.setEmail("new@example.com");

        UserEntity savedEntity = new UserEntity();
        savedEntity.setId(UUID.randomUUID());
        savedEntity.setEmail("new@example.com");

        User savedDomain = new User(
            savedEntity.getId(),
            "new@example.com",
            "hashed",
            "Jane",
            "Smith",
            UserStatus.ACTIVE,
            new HashSet<>(),
            Instant.now()
        );

        when(mapper.toEntity(domain)).thenReturn(entity);
        when(jpaRepository.save(entity)).thenReturn(savedEntity);
        when(mapper.toDomain(savedEntity)).thenReturn(savedDomain);

        // When
        User result = adapter.save(domain);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getEmail()).isEqualTo("new@example.com");
        verify(jpaRepository).save(entity);
    }
}
