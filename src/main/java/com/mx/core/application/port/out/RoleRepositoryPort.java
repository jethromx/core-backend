package com.mx.core.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.mx.core.domain.model.Role;

public interface RoleRepositoryPort {
    Optional<Role> findById(UUID id);

    Optional<Role> findByName(String name);

    List<Role> findByIds(Set<UUID> ids);

    List<Role> findAll();

    boolean existsByName(String name);

    boolean existsById(UUID id);

    Role save(Role role);

    void deleteById(UUID id);
}
