package com.mx.core.application.service.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mx.core.application.common.PageRequest;
import com.mx.core.application.common.PageResult;
import com.mx.core.application.port.in.CreateUserCommand;
import com.mx.core.application.port.in.UpdateUserCommand;
import com.mx.core.application.port.out.PasswordHasherPort;
import com.mx.core.application.port.out.RoleRepositoryPort;
import com.mx.core.application.port.out.UserRepositoryPort;
import com.mx.core.application.service.role.RoleNotFoundException;
import com.mx.core.domain.model.Role;
import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private RoleRepositoryPort roleRepository;

    @Mock
    private PasswordHasherPort passwordHasher;

    @InjectMocks
    private UserService userService;

    private UUID userId;
    private User sampleUser;
    private Role adminRole;
    private Role userRole;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        adminRole = new Role(UUID.randomUUID(), "ROLE_ADMIN", "Admin role", Set.of("*"));
        userRole = new Role(UUID.randomUUID(), "ROLE_USER", "User role", Set.of("READ"));

        sampleUser = new User(
                userId,
                "john@example.com",
                "$2a$hashedPassword",
                "John",
                "Doe",
                UserStatus.ACTIVE,
                Set.of(userRole),
                Instant.now()
        );
    }

    @Test
    @DisplayName("Should get user by ID successfully")
    void shouldGetUserByIdSuccessfully() {
        // Given
        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));

        // When
        User result = userService.getById(userId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(userId);
        assertThat(result.getEmail()).isEqualTo("john@example.com");
        verify(userRepository).findById(userId);
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when user not found by ID")
    void shouldThrowExceptionWhenUserNotFoundById() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.getById(nonExistentId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found with id:");
        verify(userRepository).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should search users with pagination")
    void shouldSearchUsersWithPagination() {
        // Given
        PageRequest pageRequest = new PageRequest(0, 20);
        User user2 = new User(
                UUID.randomUUID(),
                "jane@example.com",
                "$2a$hashedPassword",
                "Jane",
                "Smith",
                UserStatus.ACTIVE,
                Set.of(userRole),
                Instant.now()
        );
        PageResult<User> expectedResult = new PageResult<>(
                List.of(sampleUser, user2),
                0,
                20,
                2L
        );
        when(userRepository.search("john", pageRequest)).thenReturn(expectedResult);

        // When
        PageResult<User> result = userService.search("john", pageRequest);

        // Then
        assertThat(result.items()).hasSize(2);
        assertThat(result.page()).isEqualTo(0);
        assertThat(result.total()).isEqualTo(2L);
        verify(userRepository).search("john", pageRequest);
    }

    @Test
    @DisplayName("Should create user successfully")
    void shouldCreateUserSuccessfully() {
        // Given
        Set<UUID> roleIds = Set.of(userRole.getId());
        CreateUserCommand command = new CreateUserCommand(
                "newuser@example.com",
                "password123",
                "New",
                "User",
                roleIds
        );
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(roleRepository.findByIds(roleIds)).thenReturn(List.of(userRole));
        when(passwordHasher.hash("password123")).thenReturn("$2a$hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        User result = userService.create(command);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("newuser@example.com");
        assertThat(result.getFirstName()).isEqualTo("New");
        assertThat(result.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(result.getRoles()).hasSize(1);
        verify(userRepository).existsByEmail("newuser@example.com");
        verify(roleRepository).findByIds(roleIds);
        verify(passwordHasher).hash("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw UserDuplicateException when creating user with existing email")
    void shouldThrowExceptionWhenCreatingDuplicateUser() {
        // Given
        CreateUserCommand command = new CreateUserCommand(
                "john@example.com",
                "password123",
                "Duplicate",
                "User",
                null
        );
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.create(command))
                .isInstanceOf(UserDuplicateException.class)
                .hasMessageContaining("User already exists with email:");
        verify(userRepository).existsByEmail("john@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw RoleNotFoundException when creating user with non-existent roles")
    void shouldThrowExceptionWhenCreatingUserWithInvalidRoles() {
        // Given
        Set<UUID> roleIds = Set.of(UUID.randomUUID(), UUID.randomUUID());
        CreateUserCommand command = new CreateUserCommand(
                "newuser@example.com",
                "password123",
                "New",
                "User",
                roleIds
        );
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(roleRepository.findByIds(roleIds)).thenReturn(List.of(userRole)); // Only 1 role found

        // When & Then
        assertThatThrownBy(() -> userService.create(command))
                .isInstanceOf(RoleNotFoundException.class)
                .hasMessageContaining("One or more roles not found");
        verify(userRepository).existsByEmail("newuser@example.com");
        verify(roleRepository).findByIds(roleIds);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user successfully")
    void shouldUpdateUserSuccessfully() {
        // Given
        UpdateUserCommand command = new UpdateUserCommand(
                "John Updated",
                "Doe Updated",
                UserStatus.ACTIVE
        );
        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        User result = userService.update(userId, command);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("John Updated");
        assertThat(result.getLastName()).isEqualTo("Doe Updated");
        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when updating non-existent user")
    void shouldThrowExceptionWhenUpdatingNonExistentUser() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        UpdateUserCommand command = new UpdateUserCommand(
                "Updated",
                "User",
                null
        );
        when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.update(nonExistentId, command))
                .isInstanceOf(UserNotFoundException.class);
        verify(userRepository).findById(nonExistentId);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should disable user successfully")
    void shouldDisableUserSuccessfully() {
        // Given
        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userService.disable(userId);

        // Then
        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should assign roles successfully")
    void shouldAssignRolesSuccessfully() {
        // Given
        Set<UUID> roleIds = Set.of(adminRole.getId(), userRole.getId());
        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
        when(roleRepository.findByIds(roleIds)).thenReturn(List.of(adminRole, userRole));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        User result = userService.assignRoles(userId, roleIds);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRoles()).hasSize(2);
        verify(userRepository).findById(userId);
        verify(roleRepository).findByIds(roleIds);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when assigning empty roles")
    void shouldThrowExceptionWhenAssigningEmptyRoles() {
        // Given - null instead of empty set

        // When & Then
        assertThatThrownBy(() -> userService.assignRoles(userId, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Role IDs cannot be empty");
        verify(userRepository, never()).findById(any());
        verify(roleRepository, never()).findByIds(any());
    }

    @Test
    @DisplayName("Should throw RoleNotFoundException when assigning non-existent roles")
    void shouldThrowExceptionWhenAssigningInvalidRoles() {
        // Given
        Set<UUID> roleIds = Set.of(UUID.randomUUID(), UUID.randomUUID());
        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
        when(roleRepository.findByIds(roleIds)).thenReturn(List.of(userRole)); // Only 1 role found

        // When & Then
        assertThatThrownBy(() -> userService.assignRoles(userId, roleIds))
                .isInstanceOf(RoleNotFoundException.class)
                .hasMessageContaining("One or more roles not found");
        verify(userRepository).findById(userId);
        verify(roleRepository).findByIds(roleIds);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should get current user (me) successfully")
    void shouldGetMeSuccessfully() {
        // Given
        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));

        // When
        User result = userService.me(userId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(userId);
        verify(userRepository).findById(userId);
    }
}
