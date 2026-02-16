package com.mx.core.application.service.cache;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mx.core.application.port.out.RoleRepositoryPort;
import com.mx.core.domain.model.Role;
import com.mx.core.infrastructure.config.CacheConfig;

/**
 * Servicio auxiliar para cachear roles de usuario.
 * Separa la lógica de caché de UserService para evitar problemas con proxies de Spring.
 */
@Service
@Transactional(readOnly = true)
public class UserRolesCacheService {

    private final RoleRepositoryPort roleRepository;

    public UserRolesCacheService(RoleRepositoryPort roleRepository) {
        this.roleRepository = roleRepository;
    }

    /**
     * Obtiene los roles de un usuario desde caché.
     * Los roles se cachean por 30 minutos.
     * 
     * @param userId ID del usuario
     * @param roleIds IDs de los roles asignados al usuario
     * @return Lista de roles
     */
    @Cacheable(value = CacheConfig.USER_ROLES_CACHE, key = "#userId")
    public List<Role> getUserRoles(UUID userId, Set<UUID> roleIds) {
        return roleIds.stream()
            .map(roleId -> roleRepository.findById(roleId).orElse(null))
            .filter(role -> role != null)
            .collect(Collectors.toList());
    }
}
