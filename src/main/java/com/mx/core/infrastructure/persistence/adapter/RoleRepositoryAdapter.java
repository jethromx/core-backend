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
    public boolean existsById(UUID id) {
        return repo.existsById(id);
    }

    @Override
    public Role save(Role role) {
        // Si el rol ya existe, cargar la entidad existente y actualizar sus campos
        // para preservar correctamente los campos de auditoría y evitar conflictos
        if (role.getId() != null && repo.existsById(role.getId())) {
            var existing = repo.findById(role.getId()).orElseThrow();

            // Actualizar solo los campos que pueden cambiar
            existing.setDescription(role.getDescription());

            // Para @ElementCollection, es mejor limpiar y re-agregar
            existing.getPermissionKeys().clear();
            if (role.getPermissionKeys() != null && !role.getPermissionKeys().isEmpty()) {
                existing.getPermissionKeys().addAll(role.getPermissionKeys());
            }

            var saved = repo.save(existing);
            return mapper.toDomain(saved);
        }

        // Para nuevos roles, crear entidad y guardar
        var entity = mapper.toEntity(role);

        // Asegurar que permissionKeys está inicializado (evitar lazy initialization exception)
        if (entity.getPermissionKeys() == null) {
            entity.setPermissionKeys(new java.util.HashSet<>());
        }

        var saved = repo.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public void deleteById(UUID id) {
        repo.deleteById(id);
    }
}