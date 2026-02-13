package com.mx.core.application.service.role;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mx.core.application.port.in.CreateRoleCommand;
import com.mx.core.application.port.in.RoleUseCase;
import com.mx.core.application.port.in.UpdateRoleCommand;
import com.mx.core.application.port.out.RoleRepositoryPort;
import com.mx.core.domain.model.Role;

@Service
@Transactional
public class RoleService implements RoleUseCase {

    private final RoleRepositoryPort roleRepository;

    public RoleService(RoleRepositoryPort roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Role getById(UUID id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException("Role not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> list() {
        return roleRepository.findAll();
    }

    @Override
    public Role create(CreateRoleCommand cmd) {
        if (roleRepository.existsByName(cmd.name())) {
            throw new RoleDuplicateException("Role already exists with name: " + cmd.name());
        }

        Role role = new Role(
                UUID.randomUUID(),
                cmd.name(),
                cmd.description(),
                cmd.permissionKeys()
        );

        return roleRepository.save(role);
    }

    @Override
    public Role update(UUID id, UpdateRoleCommand cmd) {
        Role existingRole = getById(id);

        Role updatedRole = new Role(
                existingRole.getId(),
                existingRole.getName(), // name is immutable
                cmd.description(),
                cmd.permissionKeys()
        );

        return roleRepository.save(updatedRole);
    }

    @Override
    public void delete(UUID id) {
        getById(id); // Validates existence, throws RoleNotFoundException if not found
        roleRepository.deleteById(id);
    }
}
