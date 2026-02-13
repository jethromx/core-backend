package com.mx.core.infrastructure.persistence.mapper;


import com.mx.core.domain.model.Role;
import com.mx.core.infrastructure.persistence.jpa.entity.RoleEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RolePersistenceMapper {
    Role toDomain(RoleEntity entity);
    RoleEntity toEntity(Role domain);
}