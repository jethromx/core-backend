package com.mx.core.application.service.role;

import java.util.List;
import java.util.UUID;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mx.core.application.port.in.CreateRoleCommand;
import com.mx.core.application.port.in.RoleUseCase;
import com.mx.core.application.port.in.UpdateRoleCommand;
import com.mx.core.application.port.out.RoleRepositoryPort;
import com.mx.core.domain.model.Role;
import com.mx.core.infrastructure.config.CacheConfig;

@Service
@Transactional
public class RoleService implements RoleUseCase {

    private final RoleRepositoryPort roleRepository;

    public RoleService(RoleRepositoryPort roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.ROLE_BY_ID_CACHE, key = "#id")
    public Role getById(UUID id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException("Role not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.ROLES_CACHE, key = "'all'")
    public List<Role> list() {
        return roleRepository.findAll();
    }

    @Override
    @Caching(evict = {
        @CacheEvict(value = CacheConfig.ROLES_CACHE, allEntries = true),
        @CacheEvict(value = CacheConfig.USER_ROLES_CACHE, allEntries = true)
    })
    public Role create(CreateRoleCommand cmd) {
        if (roleRepository.existsByName(cmd.name())) {
            throw new RoleDuplicateException("Role already exists with name: " + cmd.name());
        }

        // NO generar UUID aquí - dejar que JPA lo genere con @GeneratedValue
        Role role = new Role(
                null,  // ID null para nuevas entidades
                cmd.name(),
                cmd.description(),
                cmd.permissionKeys()
        );

        return roleRepository.save(role);
    }

    @Override
    @Caching(evict = {
        @CacheEvict(value = CacheConfig.ROLES_CACHE, allEntries = true),
        @CacheEvict(value = CacheConfig.ROLE_BY_ID_CACHE, key = "#id"),
        @CacheEvict(value = CacheConfig.USER_ROLES_CACHE, allEntries = true)
    })
    public Role update(UUID id, UpdateRoleCommand cmd) {
        // Cargar el rol existente sin cache para evitar problemas de concurrencia
        Role existingRole = roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException("Role not found with id: " + id));

        // Crear nueva instancia con los datos actualizados
        Role updatedRole = new Role(
                existingRole.getId(),
                existingRole.getName(), // name is immutable
                cmd.description(),
                cmd.permissionKeys()
        );

        return roleRepository.save(updatedRole);
    }

    @Override
    @Caching(evict = {
        @CacheEvict(value = CacheConfig.ROLES_CACHE, allEntries = true),
        @CacheEvict(value = CacheConfig.ROLE_BY_ID_CACHE, key = "#id"),
        @CacheEvict(value = CacheConfig.USER_ROLES_CACHE, allEntries = true)
    })
    public void delete(UUID id) {
        getById(id); // Validates existence, throws RoleNotFoundException if not found
        roleRepository.deleteById(id);
    }
}
