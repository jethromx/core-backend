package com.mx.core.application.port.in;

import java.util.List;
import java.util.UUID;

import com.mx.core.domain.model.Role;

public interface RoleUseCase {

    Role getById(UUID id);

    List<Role> list();

    Role create(CreateRoleCommand cmd);

    Role update(UUID id, UpdateRoleCommand cmd);

    void delete(UUID id);
}
