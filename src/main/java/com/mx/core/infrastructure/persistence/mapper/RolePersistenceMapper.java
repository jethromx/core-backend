package com.mx.core.infrastructure.persistence.mapper;


import com.mx.core.domain.model.Role;
import com.mx.core.infrastructure.persistence.jpa.entity.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.HashSet;
import java.util.Set;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RolePersistenceMapper {
    Role toDomain(RoleEntity entity);

    @Mapping(target = "permissionKeys", expression = "java(mapPermissionKeys(domain.getPermissionKeys()))")
    RoleEntity toEntity(Role domain);

    /**
     * Mapear permissionKeys asegurando que nunca sea null
     */
    default Set<String> mapPermissionKeys(Set<String> permissionKeys) {
        if (permissionKeys == null) {
            return new HashSet<>();
        }
        return new HashSet<>(permissionKeys);
    }
}

