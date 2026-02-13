package com.mx.core.application.service.user;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mx.core.application.common.PageRequest;
import com.mx.core.application.common.PageResult;
import com.mx.core.application.port.in.CreateUserCommand;
import com.mx.core.application.port.in.UpdateUserCommand;
import com.mx.core.application.port.in.UserUseCase;
import com.mx.core.application.port.out.PasswordHasherPort;
import com.mx.core.application.port.out.RoleRepositoryPort;
import com.mx.core.application.port.out.UserRepositoryPort;
import com.mx.core.application.service.role.RoleNotFoundException;
import com.mx.core.domain.model.Role;
import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;

@Service
@Transactional
public class UserService implements UserUseCase {

    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final PasswordHasherPort passwordHasher;

    public UserService(UserRepositoryPort userRepository,
                       RoleRepositoryPort roleRepository,
                       PasswordHasherPort passwordHasher) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<User> search(String query, PageRequest pageRequest) {
        return userRepository.search(query, pageRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<User> searchWithFilters(String query, String email, UserStatus status, PageRequest pageRequest) {
        return userRepository.searchWithFilters(query, email, status, pageRequest);
    }

    @Override
    public User create(CreateUserCommand cmd) {
        if (userRepository.existsByEmail(cmd.email())) {
            throw new UserDuplicateException("User already exists with email: " + cmd.email());
        }

        Set<Role> roles = new HashSet<>();
        if (cmd.rolesIds() != null && !cmd.rolesIds().isEmpty()) {
            roles = new HashSet<>(roleRepository.findByIds(cmd.rolesIds()));
            if (roles.size() != cmd.rolesIds().size()) {
                throw new RoleNotFoundException("One or more roles not found");
            }
        }

        String hashedPassword = passwordHasher.hash(cmd.password());

        User user = new User(
                UUID.randomUUID(),
                cmd.email(),
                hashedPassword,
                cmd.firstName(),
                cmd.lastName(),
                UserStatus.ACTIVE,
                roles,
                Instant.now()
        );

        return userRepository.save(user);
    }

    @Override
    public User update(UUID id, UpdateUserCommand cmd) {
        User existingUser = getById(id);

        existingUser.updateProfile(
                cmd.firstName(),
                cmd.lastName()
        );

        if (cmd.status() != null) {
            existingUser.changeStatus(cmd.status());
        }

        return userRepository.save(existingUser);
    }

    @Override
    public void disable(UUID id) {
        User user = getById(id);
        user.changeStatus(UserStatus.DISABLED);
        userRepository.save(user);
    }

    @Override
    public User assignRoles(UUID userId, Set<UUID> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            throw new IllegalArgumentException("Role IDs cannot be empty");
        }

        User user = getById(userId);

        Set<Role> roles = new HashSet<>(roleRepository.findByIds(roleIds));
        if (roles.size() != roleIds.size()) {
            throw new RoleNotFoundException("One or more roles not found");
        }

        user.assignRoles(roles);
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User me(UUID userId) {
        return getById(userId);
    }
}
