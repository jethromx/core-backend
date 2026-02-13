package com.mx.core.infrastructure.persistence.adapter;


import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.mx.core.application.port.out.RoleRepositoryPort;
import com.mx.core.domain.model.Role;
import com.mx.core.infrastructure.persistence.jpa.repository.RoleJpaRepository;
import com.mx.core.infrastructure.persistence.mapper.RolePersistenceMapper;

@Component
public class RoleRepositoryAdapter implements RoleRepositoryPort {

    private final RoleJpaRepository repo;
    private final RolePersistenceMapper mapper;

    public RoleRepositoryAdapter(RoleJpaRepository repo, RolePersistenceMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public Optional<Role> findById(UUID id) {
        return repo.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Role> findByName(String name) {
        return repo.findByName(name).map(mapper::toDomain);
    }

    @Override
    public List<Role> findByIds(Set<UUID> ids) {
        return repo.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Role> findAll() {
        return repo.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByName(String name) {
        return repo.existsByName(name);
    }

    @Override
    public Role save(Role role) {
        return mapper.toDomain(repo.save(mapper.toEntity(role)));
    }

    @Override
    public void deleteById(UUID id) {
        repo.deleteById(id);
    }
}