package com.mx.core.application.port.in;

import java.util.Set;
import java.util.UUID;

import com.mx.core.application.common.PageRequest;
import com.mx.core.application.common.PageResult;
import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;

public interface UserUseCase {
    User getById(UUID id);

    PageResult<User> search(String query, PageRequest pageRequest);

    PageResult<User> searchWithFilters(String query, String email, UserStatus status, PageRequest pageRequest);

    User create(CreateUserCommand cmd);

    User update(UUID id, UpdateUserCommand cmd);

    void disable(UUID id);

    User assignRoles(UUID userId, Set<UUID> roleIds);

    User me(UUID userId);
}
