package com.mx.core.infrastructure.persistence.adapter;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mx.core.domain.model.RefreshToken;
import com.mx.core.infrastructure.persistence.jpa.entity.RefreshTokenEntity;
import com.mx.core.infrastructure.persistence.jpa.repository.RefreshTokenJpaRepository;
import com.mx.core.infrastructure.persistence.mapper.RefreshTokenPersistenceMapper;

class RefreshTokenRepositoryAdapterTest {

    private RefreshTokenJpaRepository jpaRepository;
    private RefreshTokenPersistenceMapper mapper;
    private RefreshTokenRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(RefreshTokenJpaRepository.class);
        mapper = mock(RefreshTokenPersistenceMapper.class);
        adapter = new RefreshTokenRepositoryAdapter(jpaRepository, mapper);
    }

    @Test
    void shouldFindRefreshTokenByJti() {
        // Given
        String jti = "test-jti-123";
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setJti(jti);
        
        RefreshToken domain = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            jti,
            "test-family",
            Instant.now().plusSeconds(86400),
            Instant.now(),
            null,
            null, null, null, Instant.now()
        );

        when(jpaRepository.findByJti(jti)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        // When
        Optional<RefreshToken> result = adapter.findByJti(jti);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getJti()).isEqualTo(jti);
        verify(jpaRepository).findByJti(jti);
    }

    @Test
    void shouldReturnEmptyWhenTokenNotFoundByJti() {
        // Given
        String jti = "non-existent-jti";
        when(jpaRepository.findByJti(jti)).thenReturn(Optional.empty());

        // When
        Optional<RefreshToken> result = adapter.findByJti(jti);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindRefreshTokenByJtiWithMultipleCalls() {
        // Given
        String jti1 = "test-jti-1";
        String jti2 = "test-jti-2";
        
        RefreshTokenEntity entity1 = new RefreshTokenEntity();
        entity1.setJti(jti1);
        
        RefreshTokenEntity entity2 = new RefreshTokenEntity();
        entity2.setJti(jti2);
        
        RefreshToken token1 = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            jti1,
            "test-family-1",
            Instant.now().plusSeconds(86400),
            Instant.now(),
            null,
            null, null, null, Instant.now()
        );
        
        RefreshToken token2 = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            jti2,
            "test-family-2",
            Instant.now().plusSeconds(86400),
            Instant.now(),
            null,
            null, null, null, Instant.now()
        );

        when(jpaRepository.findByJti(jti1)).thenReturn(Optional.of(entity1));
        when(jpaRepository.findByJti(jti2)).thenReturn(Optional.of(entity2));
        when(mapper.toDomain(entity1)).thenReturn(token1);
        when(mapper.toDomain(entity2)).thenReturn(token2);

        // When
        Optional<RefreshToken> result1 = adapter.findByJti(jti1);
        Optional<RefreshToken> result2 = adapter.findByJti(jti2);

        // Then
        assertThat(result1).isPresent();
        assertThat(result2).isPresent();
        assertThat(result1.get().getJti()).isEqualTo(jti1);
        assertThat(result2.get().getJti()).isEqualTo(jti2);
    }

    @Test
    void shouldSaveRefreshToken() {
        // Given
        RefreshToken domain = new RefreshToken(
            null,
            UUID.randomUUID(),
            "new-jti",
            "new-family",
            Instant.now().plusSeconds(86400),
            Instant.now(),
            null,
            null, null, null, Instant.now()
        );

        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setJti("new-jti");

        RefreshTokenEntity savedEntity = new RefreshTokenEntity();
        savedEntity.setId(UUID.randomUUID());
        savedEntity.setJti("new-jti");

        RefreshToken savedDomain = new RefreshToken(
            savedEntity.getId(),
            domain.getUserId(),
            "new-jti",
            "new-family",
            domain.getExpiresAt(),
            domain.getCreatedAt(),
            null,
            null, null, null, domain.getCreatedAt()
        );

        when(mapper.toEntity(domain)).thenReturn(entity);
        when(jpaRepository.save(entity)).thenReturn(savedEntity);
        when(mapper.toDomain(savedEntity)).thenReturn(savedDomain);

        // When
        RefreshToken result = adapter.save(domain);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getJti()).isEqualTo("new-jti");
        verify(jpaRepository).save(entity);
    }
}
