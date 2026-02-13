package com.mx.core.application.port.out;

import java.util.Optional;
import java.util.UUID;

import com.mx.core.application.common.PageRequest;
import com.mx.core.application.common.PageResult;
import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;

public interface UserRepositoryPort {
    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    PageResult<User> search(String query, PageRequest pageRequest);

    PageResult<User> searchWithFilters(String query, String email, UserStatus status, PageRequest pageRequest);

    User save(User user);
}
