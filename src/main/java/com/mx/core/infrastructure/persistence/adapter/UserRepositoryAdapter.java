package com.mx.core.infrastructure.persistence.adapter;


import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.mx.core.application.common.PageRequest;
import com.mx.core.application.common.PageResult;
import com.mx.core.application.port.out.UserRepositoryPort;
import com.mx.core.domain.model.User;
import com.mx.core.infrastructure.persistence.jpa.repository.UserJpaRepository;
import com.mx.core.infrastructure.persistence.mapper.UserPersistenceMapper;

@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository repo;
    private final UserPersistenceMapper mapper;

    public UserRepositoryAdapter(UserJpaRepository repo, UserPersistenceMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return repo.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repo.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repo.existsByEmail(email);
    }

    @Override
    public PageResult<User> search(String query, PageRequest pageRequest) {
        org.springframework.data.domain.PageRequest springPageRequest = 
                org.springframework.data.domain.PageRequest.of(
                        pageRequest.page(),
                        pageRequest.size()
                );

        Page<User> page = repo.searchUsers(query, springPageRequest)
                .map(mapper::toDomain);

        return new PageResult<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements()
        );
    }

    @Override
    public PageResult<User> searchWithFilters(String query, String email, 
                                             com.mx.core.domain.model.UserStatus status, 
                                             PageRequest pageRequest) {
        org.springframework.data.domain.PageRequest springPageRequest = 
                org.springframework.data.domain.PageRequest.of(
                        pageRequest.page(),
                        pageRequest.size()
                );

        Page<User> page = repo.searchUsersWithFilters(query, email, status, springPageRequest)
                .map(mapper::toDomain);

        return new PageResult<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements()
        );
    }

    @Override
    public User save(User user) {
        var saved = repo.save(mapper.toEntity(user));
        return mapper.toDomain(saved);
    }
}
