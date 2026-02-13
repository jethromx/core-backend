package com.mx.core.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.mx.core.domain.model.User;
import com.mx.core.infrastructure.persistence.jpa.entity.UserEntity;

@Mapper(componentModel = "spring", uses = {RolePersistenceMapper.class})
public interface UserPersistenceMapper {

    // UserEntity.status es String y domain.UserStatus es enum: ideal mapearlo explícito
    @Mapping(target = "status", expression = "java(UserStatus.valueOf(entity.getStatus()))")
    User toDomain(UserEntity entity);

    @Mapping(target = "status", expression = "java(domain.getStatus().name())")
    UserEntity toEntity(User domain);
}
