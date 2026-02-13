package com.mx.core.infrastructure.persistence.adapter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mx.core.application.port.out.RefreshTokenRepositoryPort;
import com.mx.core.domain.model.RefreshToken;
import com.mx.core.infrastructure.persistence.jpa.repository.RefreshTokenJpaRepository;
import com.mx.core.infrastructure.persistence.mapper.RefreshTokenPersistenceMapper;

@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepositoryPort {

    private final RefreshTokenJpaRepository repo;
    private final RefreshTokenPersistenceMapper mapper;

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository repo, RefreshTokenPersistenceMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public Optional<RefreshToken> findByJti(String jti) {
        return repo.findByJti(jti).map(mapper::toDomain);
    }

    @Override
    public Optional<RefreshToken> findById(UUID id) {
        return repo.findById(id).map(mapper::toDomain);
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        return mapper.toDomain(repo.save(mapper.toEntity(token)));
    }

    @Override
    public long countActiveTokensByUser(UUID userId, Instant now) {
        return repo.countActiveTokensByUser(userId, now);
    }

    @Override
    public List<RefreshToken> findActiveTokensByUser(UUID userId, Instant now) {
        return repo.findActiveTokensByUser(userId, now).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<RefreshToken> findByTokenFamily(String tokenFamily) {
        return repo.findByTokenFamily(tokenFamily).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public int revokeAllByUser(UUID userId, Instant revokedAt) {
        return repo.revokeAllByUser(userId, revokedAt);
    }

    @Override
    @Transactional
    public int revokeAllByTokenFamily(String tokenFamily, Instant revokedAt) {
        return repo.revokeAllByTokenFamily(tokenFamily, revokedAt);
    }
}
