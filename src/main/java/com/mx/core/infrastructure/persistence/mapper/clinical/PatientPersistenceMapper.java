package com.mx.core.infrastructure.persistence.mapper.clinical;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.mx.core.domain.model.clinical.Patient;
import com.mx.core.domain.valueobject.clinical.Address;
import com.mx.core.domain.valueobject.clinical.EmergencyContact;
import com.mx.core.infrastructure.persistence.entity.clinical.PatientEntity;

/**
 * Mapper entre Patient (dominio) y PatientEntity (persistencia).
 */
@Mapper(componentModel = "spring")
public interface PatientPersistenceMapper {
    
    @Mapping(target = "address", expression = "java(mapAddress(entity))")
    @Mapping(target = "emergencyContact", expression = "java(mapEmergencyContact(entity))")
    Patient toDomain(PatientEntity entity);
    
    @Mapping(target = "addressStreet", source = "address.street")
    @Mapping(target = "addressCity", source = "address.city")
    @Mapping(target = "addressState", source = "address.state")
    @Mapping(target = "addressPostalCode", source = "address.postalCode")
    @Mapping(target = "addressCountry", source = "address.country")
    @Mapping(target = "emergencyContactName", source = "emergencyContact.name")
    @Mapping(target = "emergencyContactPhone", source = "emergencyContact.phone")
    @Mapping(target = "emergencyContactRelationship", source = "emergencyContact.relationship")
    PatientEntity toEntity(Patient domain);
    
    default Address mapAddress(PatientEntity entity) {
        if (entity.getAddressStreet() == null && entity.getAddressCity() == null &&
            entity.getAddressState() == null && entity.getAddressPostalCode() == null &&
            entity.getAddressCountry() == null) {
            return Address.empty();
        }
        return new Address(
            entity.getAddressStreet(),
            entity.getAddressCity(),
            entity.getAddressState(),
            entity.getAddressPostalCode(),
            entity.getAddressCountry()
        );
    }
    
    default EmergencyContact mapEmergencyContact(PatientEntity entity) {
        if (entity.getEmergencyContactName() == null && 
            entity.getEmergencyContactPhone() == null &&
            entity.getEmergencyContactRelationship() == null) {
            return EmergencyContact.empty();
        }
        return new EmergencyContact(
            entity.getEmergencyContactName(),
            entity.getEmergencyContactPhone(),
            entity.getEmergencyContactRelationship()
        );
    }
}
