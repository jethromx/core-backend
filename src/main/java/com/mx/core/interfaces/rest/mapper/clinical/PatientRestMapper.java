package com.mx.core.interfaces.rest.mapper.clinical;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.mx.core.domain.model.clinical.Patient;
import com.mx.core.domain.valueobject.clinical.Address;
import com.mx.core.domain.valueobject.clinical.EmergencyContact;
import com.mx.core.interfaces.rest.dto.clinical.patient.AddressDto;
import com.mx.core.interfaces.rest.dto.clinical.patient.EmergencyContactDto;
import com.mx.core.interfaces.rest.dto.clinical.patient.PatientResponse;

/**
 * Mapper entre Patient (dominio) y DTOs REST.
 */
@Mapper(componentModel = "spring")
public interface PatientRestMapper {
    
    @Mapping(target = "fullName", expression = "java(patient.getFullName())")
    @Mapping(target = "age", expression = "java(patient.getAge())")
    PatientResponse toResponse(Patient patient);
    
    default AddressDto toAddressDto(Address address) {
        if (address == null || address.isEmpty()) {
            return null;
        }
        return new AddressDto(
            address.street(),
            address.city(),
            address.state(),
            address.postalCode(),
            address.country()
        );
    }
    
    default Address toAddress(AddressDto dto) {
        if (dto == null) {
            return Address.empty();
        }
        return new Address(
            dto.street(),
            dto.city(),
            dto.state(),
            dto.postalCode(),
            dto.country()
        );
    }
    
    default EmergencyContactDto toEmergencyContactDto(EmergencyContact contact) {
        if (contact == null || contact.isEmpty()) {
            return null;
        }
        return new EmergencyContactDto(
            contact.name(),
            contact.phone(),
            contact.relationship()
        );
    }
    
    default EmergencyContact toEmergencyContact(EmergencyContactDto dto) {
        if (dto == null) {
            return EmergencyContact.empty();
        }
        return new EmergencyContact(
            dto.name(),
            dto.phone(),
            dto.relationship()
        );
    }
}
