package com.mx.core.infrastructure.persistence.mapper;

import com.mx.core.domain.model.RefreshToken;
import com.mx.core.infrastructure.persistence.jpa.entity.RefreshTokenEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RefreshTokenPersistenceMapper {

    @Mapping(target = "revokedAt", source = "revokedAt")
    @Mapping(target = "revoke", ignore = true)
    RefreshToken toDomain(RefreshTokenEntity entity);
    RefreshTokenEntity toEntity(RefreshToken domain);
}
