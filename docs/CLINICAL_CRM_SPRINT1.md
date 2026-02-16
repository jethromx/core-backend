# 🚀 Clinical CRM - Sprint 1: Fundamentos y Gestión de Pacientes

**Sprint:** 1 de 6  
**Duración:** 2 semanas  
**Objetivo:** Establecer fundamentos del CRM e implementar gestión completa de pacientes

---

## 🎯 Objetivos del Sprint

1. ✅ Crear nuevos roles (ADMIN, PROFESIONAL, ASISTENTE)
2. ✅ Definir permisos específicos del CRM clínico
3. ✅ Implementar modelo de dominio Patient
4. ✅ CRUD completo de pacientes con RBAC
5. ✅ Tests unitarios + integración
6. ✅ Documentación API

---

## 📋 Tareas Detalladas

### 1️⃣ Base de Datos y Migraciones

#### Tarea 1.1: Crear permisos clínicos
**Archivo:** `V14__insert_clinical_permissions.sql`  
**Estimación:** 1 hora

```sql
-- Patient permissions
INSERT INTO permissions (name, description, created_at) VALUES 
('CLINICAL_PATIENT_CREATE', 'Crear pacientes', NOW()),
('CLINICAL_PATIENT_READ_OWN', 'Ver pacientes propios', NOW()),
('CLINICAL_PATIENT_READ_ALL', 'Ver todos los pacientes', NOW()),
('CLINICAL_PATIENT_READ_BASIC', 'Ver info básica de pacientes (sin historia clínica)', NOW()),
('CLINICAL_PATIENT_UPDATE_OWN', 'Actualizar pacientes propios', NOW()),
('CLINICAL_PATIENT_UPDATE_ALL', 'Actualizar cualquier paciente', NOW()),
('CLINICAL_PATIENT_DELETE', 'Eliminar pacientes', NOW());

-- ... (otros permisos del plan)
```

#### Tarea 1.2: Crear roles clínicos
**Archivo:** `V13__insert_clinical_roles.sql`  
**Estimación:** 1 hora

```sql
-- Crear roles
INSERT INTO roles (name, description, created_at) VALUES 
('ADMIN', 'Administrador del consultorio', NOW()),
('PROFESIONAL', 'Profesional de la salud (médico, psicólogo, etc.)', NOW()),
('ASISTENTE', 'Asistente/Recepcionista', NOW());

-- Asignar permisos según matriz RBAC
-- ... (según documento de estructura)
```

#### Tarea 1.3: Crear tabla patients
**Archivo:** `V6__create_patients_table.sql`  
**Estimación:** 2 horas

```sql
CREATE TABLE patients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    
    -- Address (embedded)
    address_street VARCHAR(200),
    address_city VARCHAR(100),
    address_state VARCHAR(100),
    address_postal_code VARCHAR(20),
    address_country VARCHAR(100),
    
    -- Emergency contact (embedded)
    emergency_contact_name VARCHAR(200),
    emergency_contact_phone VARCHAR(20),
    emergency_contact_relationship VARCHAR(100),
    
    -- Ownership and status
    assigned_professional_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    general_notes TEXT,
    
    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID NOT NULL,
    
    CONSTRAINT fk_assigned_professional FOREIGN KEY (assigned_professional_id) 
        REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_created_by FOREIGN KEY (created_by) 
        REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT chk_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_patients_assigned_professional ON patients(assigned_professional_id);
CREATE INDEX idx_patients_status ON patients(status);
CREATE INDEX idx_patients_last_name ON patients(last_name);
CREATE INDEX idx_patients_created_at ON patients(created_at DESC);
```

---

### 2️⃣ Capa de Dominio

#### Tarea 2.1: Value Objects
**Estimación:** 2 horas

**Archivo:** `Gender.java`
```java
package com.mx.core.domain.valueobject.clinical;

public enum Gender {
    MALE,
    FEMALE,
    OTHER,
    PREFER_NOT_TO_SAY
}
```

**Archivo:** `PatientStatus.java`
```java
package com.mx.core.domain.valueobject.clinical;

public enum PatientStatus {
    ACTIVE,
    INACTIVE
}
```

**Archivo:** `Address.java`
```java
package com.mx.core.domain.valueobject.clinical;

public record Address(
    String street,
    String city,
    String state,
    String postalCode,
    String country
) {
    public Address {
        // Validaciones básicas
        if (street != null && street.length() > 200) {
            throw new IllegalArgumentException("Street too long");
        }
    }
}
```

**Archivo:** `EmergencyContact.java`
```java
package com.mx.core.domain.valueobject.clinical;

public record EmergencyContact(
    String name,
    String phone,
    String relationship
) {
    public EmergencyContact {
        if (name != null && name.isBlank()) {
            throw new IllegalArgumentException("Emergency contact name cannot be blank");
        }
    }
}
```

#### Tarea 2.2: Modelo Patient
**Archivo:** `Patient.java`  
**Estimación:** 3 horas

```java
package com.mx.core.domain.model.clinical;

import com.mx.core.domain.valueobject.clinical.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Patient {
    
    private UUID id;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String phone;
    private String email;
    private Address address;
    private EmergencyContact emergencyContact;
    private UUID assignedProfessionalId;
    private PatientStatus status;
    private String generalNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID createdBy;
    
    // Constructor privado
    private Patient(Builder builder) {
        this.id = builder.id;
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.dateOfBirth = builder.dateOfBirth;
        this.gender = builder.gender;
        this.phone = builder.phone;
        this.email = builder.email;
        this.address = builder.address;
        this.emergencyContact = builder.emergencyContact;
        this.assignedProfessionalId = builder.assignedProfessionalId;
        this.status = builder.status != null ? builder.status : PatientStatus.ACTIVE;
        this.generalNotes = builder.generalNotes;
        this.createdAt = builder.createdAt != null ? builder.createdAt : LocalDateTime.now();
        this.updatedAt = builder.updatedAt != null ? builder.updatedAt : LocalDateTime.now();
        this.createdBy = builder.createdBy;
        
        validate();
    }
    
    private void validate() {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (dateOfBirth == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future");
        }
        if (gender == null) {
            throw new IllegalArgumentException("Gender is required");
        }
        if (assignedProfessionalId == null) {
            throw new IllegalArgumentException("Assigned professional is required");
        }
        if (createdBy == null) {
            throw new IllegalArgumentException("Created by is required");
        }
    }
    
    // Métodos de negocio
    public void deactivate() {
        this.status = PatientStatus.INACTIVE;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void reactivate() {
        this.status = PatientStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateContactInfo(String phone, String email, Address address) {
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void reassignToProfessional(UUID newProfessionalId) {
        if (newProfessionalId == null) {
            throw new IllegalArgumentException("New professional ID cannot be null");
        }
        this.assignedProfessionalId = newProfessionalId;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public int getAge() {
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }
    
    public boolean isActive() {
        return status == PatientStatus.ACTIVE;
    }
    
    // Getters
    // ... (todos los getters)
    
    // Builder Pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private UUID id;
        private String firstName;
        private String lastName;
        private LocalDate dateOfBirth;
        private Gender gender;
        private String phone;
        private String email;
        private Address address;
        private EmergencyContact emergencyContact;
        private UUID assignedProfessionalId;
        private PatientStatus status;
        private String generalNotes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private UUID createdBy;
        
        // Setters fluent
        public Builder id(UUID id) {
            this.id = id;
            return this;
        }
        
        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }
        
        // ... (resto de setters)
        
        public Patient build() {
            return new Patient(this);
        }
    }
}
```

#### Tarea 2.3: Excepciones
**Estimación:** 1 hora

```java
package com.mx.core.domain.exception.clinical;

public class PatientNotFoundException extends RuntimeException {
    public PatientNotFoundException(String message) {
        super(message);
    }
    
    public PatientNotFoundException(UUID patientId) {
        super("Patient not found with ID: " + patientId);
    }
}
```

---

### 3️⃣ Capa de Aplicación

#### Tarea 3.1: Puertos de Entrada (Use Cases)
**Estimación:** 2 horas

```java
package com.mx.core.application.port.in.clinical.patient;

public interface CreatePatientUseCase {
    Patient create(CreatePatientCommand command);
}

public record CreatePatientCommand(
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    Gender gender,
    String phone,
    String email,
    Address address,
    EmergencyContact emergencyContact,
    UUID assignedProfessionalId,
    String generalNotes,
    UUID createdBy
) {}
```

```java
package com.mx.core.application.port.in.clinical.patient;

public interface ListPatientsUseCase {
    Page<Patient> list(ListPatientsQuery query);
}

public record ListPatientsQuery(
    UUID professionalId,  // null = todos (solo ADMIN)
    PatientStatus status,
    String search,        // busca en nombre
    Pageable pageable
) {}
```

#### Tarea 3.2: Puerto de Salida (Repository)
**Estimación:** 1 hora

```java
package com.mx.core.application.port.out.clinical;

public interface PatientRepositoryPort {
    Patient save(Patient patient);
    Optional<Patient> findById(UUID id);
    Page<Patient> findAll(Pageable pageable);
    Page<Patient> findByAssignedProfessional(UUID professionalId, Pageable pageable);
    Page<Patient> findByStatus(PatientStatus status, Pageable pageable);
    Page<Patient> searchByName(String searchTerm, Pageable pageable);
    void deleteById(UUID id);
    boolean existsById(UUID id);
}
```

#### Tarea 3.3: Servicio de Aplicación
**Archivo:** `PatientService.java`  
**Estimación:** 4 horas

```java
package com.mx.core.application.service.clinical;

@Service
@Transactional
public class PatientService implements 
    CreatePatientUseCase,
    UpdatePatientUseCase,
    GetPatientUseCase,
    ListPatientsUseCase,
    DeletePatientUseCase {
    
    private final PatientRepositoryPort patientRepository;
    private final AuditService auditService;
    
    @Override
    public Patient create(CreatePatientCommand command) {
        log.info("Creating patient: {} {}", command.firstName(), command.lastName());
        
        Patient patient = Patient.builder()
            .firstName(command.firstName())
            .lastName(command.lastName())
            .dateOfBirth(command.dateOfBirth())
            .gender(command.gender())
            .phone(command.phone())
            .email(command.email())
            .address(command.address())
            .emergencyContact(command.emergencyContact())
            .assignedProfessionalId(command.assignedProfessionalId())
            .generalNotes(command.generalNotes())
            .createdBy(command.createdBy())
            .build();
        
        Patient saved = patientRepository.save(patient);
        
        auditService.log(AuditAction.PATIENT_CREATED, 
            "Patient created: " + saved.getFullName(),
            saved.getId());
        
        log.info("Patient created successfully with ID: {}", saved.getId());
        return saved;
    }
    
    @Override
    public Page<Patient> list(ListPatientsQuery query) {
        // Implementar lógica de filtrado según permisos
        // Si professionalId es null y usuario no es ADMIN -> error
        // Si usuario es PROFESIONAL -> solo sus pacientes
        // Si usuario es ADMIN -> todos
        
        if (query.search() != null && !query.search().isBlank()) {
            return patientRepository.searchByName(query.search(), query.pageable());
        }
        
        if (query.professionalId() != null) {
            return patientRepository.findByAssignedProfessional(
                query.professionalId(), query.pageable());
        }
        
        if (query.status() != null) {
            return patientRepository.findByStatus(query.status(), query.pageable());
        }
        
        return patientRepository.findAll(query.pageable());
    }
    
    // ... otros métodos
}
```

---

### 4️⃣ Capa de Infraestructura

#### Tarea 4.1: Entidad JPA
**Estimación:** 2 horas

```java
package com.mx.core.infrastructure.persistence.entity.clinical;

@Entity
@Table(name = "patients")
public class PatientEntity {
    
    @Id
    private UUID id;
    
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;
    
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;
    
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender;
    
    // ... resto de campos
    
    @Column(name = "assigned_professional_id", nullable = false)
    private UUID assignedProfessionalId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PatientStatus status;
    
    // Audit fields
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by", nullable = false, updatable = false)
    private UUID createdBy;
    
    @PrePersist
    void prePersist() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (status == null) status = PatientStatus.ACTIVE;
    }
    
    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters y Setters
}
```

#### Tarea 4.2: Repository JPA
**Estimación:** 1 hora

```java
package com.mx.core.infrastructure.persistence.repository.clinical;

@Repository
public interface JpaPatientRepository extends JpaRepository<PatientEntity, UUID> {
    
    Page<PatientEntity> findByAssignedProfessionalId(
        UUID professionalId, Pageable pageable);
    
    Page<PatientEntity> findByStatus(
        PatientStatus status, Pageable pageable);
    
    @Query("SELECT p FROM PatientEntity p WHERE " +
           "LOWER(p.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.lastName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<PatientEntity> searchByName(
        @Param("search") String search, Pageable pageable);
}
```

#### Tarea 4.3: Mapper
**Estimación:** 2 horas

```java
package com.mx.core.infrastructure.persistence.mapper.clinical;

@Mapper(componentModel = "spring")
public interface PatientPersistenceMapper {
    
    @Mapping(target = "address", source = ".")
    @Mapping(target = "emergencyContact", source = ".")
    Patient toDomain(PatientEntity entity);
    
    @Mapping(target = "addressStreet", source = "address.street")
    @Mapping(target = "addressCity", source = "address.city")
    // ... resto de mappings
    PatientEntity toEntity(Patient domain);
    
    default Address mapAddress(PatientEntity entity) {
        if (entity.getAddressStreet() == null) return null;
        return new Address(
            entity.getAddressStreet(),
            entity.getAddressCity(),
            entity.getAddressState(),
            entity.getAddressPostalCode(),
            entity.getAddressCountry()
        );
    }
    
    default EmergencyContact mapEmergencyContact(PatientEntity entity) {
        if (entity.getEmergencyContactName() == null) return null;
        return new EmergencyContact(
            entity.getEmergencyContactName(),
            entity.getEmergencyContactPhone(),
            entity.getEmergencyContactRelationship()
        );
    }
}
```

#### Tarea 4.4: Adapter
**Estimación:** 1 hora

```java
package com.mx.core.infrastructure.persistence.adapter.clinical;

@Component
public class PatientRepositoryAdapter implements PatientRepositoryPort {
    
    private final JpaPatientRepository jpaRepository;
    private final PatientPersistenceMapper mapper;
    
    // Implementar todos los métodos del puerto
}
```

---

### 5️⃣ Capa de Interfaces (REST API)

#### Tarea 5.1: DTOs
**Estimación:** 2 horas

```java
package com.mx.core.interfaces.rest.dto.clinical.patient;

public record CreatePatientRequest(
    @NotBlank String firstName,
    @NotBlank String lastName,
    @NotNull @Past LocalDate dateOfBirth,
    @NotNull Gender gender,
    String phone,
    @Email String email,
    AddressDto address,
    EmergencyContactDto emergencyContact,
    @NotNull UUID assignedProfessionalId,
    String generalNotes
) {}

public record PatientResponse(
    UUID id,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    Gender gender,
    String phone,
    String email,
    AddressDto address,
    EmergencyContactDto emergencyContact,
    UUID assignedProfessionalId,
    String professionalName,
    PatientStatus status,
    String generalNotes,
    int age,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
```

#### Tarea 5.2: Controller
**Estimación:** 3 horas

```java
package com.mx.core.interfaces.rest.controller.clinical;

@RestController
@RequestMapping("/api/v1/clinical/patients")
@Tag(name = "Patients", description = "Patient management")
public class PatientController {
    
    private final CreatePatientUseCase createPatientUseCase;
    private final ListPatientsUseCase listPatientsUseCase;
    // ... otros use cases
    
    @PostMapping
    @PreAuthorize("hasAnyAuthority('CLINICAL_PATIENT_CREATE')")
    public ResponseEntity<PatientResponse> create(@Valid @RequestBody CreatePatientRequest request) {
        UUID currentUserId = getCurrentUserId();
        
        CreatePatientCommand command = new CreatePatientCommand(
            request.firstName(),
            request.lastName(),
            request.dateOfBirth(),
            request.gender(),
            request.phone(),
            request.email(),
            mapAddress(request.address()),
            mapEmergencyContact(request.emergencyContact()),
            request.assignedProfessionalId(),
            request.generalNotes(),
            currentUserId
        );
        
        Patient patient = createPatientUseCase.create(command);
        PatientResponse response = mapper.toResponse(patient);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    @PreAuthorize("hasAnyAuthority('CLINICAL_PATIENT_READ_OWN', 'CLINICAL_PATIENT_READ_ALL')")
    public ResponseEntity<Page<PatientResponse>> list(
        @RequestParam(required = false) UUID professionalId,
        @RequestParam(required = false) PatientStatus status,
        @RequestParam(required = false) String search,
        Pageable pageable
    ) {
        // Validar permisos: si no es ADMIN, solo puede ver sus propios pacientes
        UUID currentUserId = getCurrentUserId();
        boolean isAdmin = hasAuthority("CLINICAL_PATIENT_READ_ALL");
        
        if (!isAdmin && (professionalId == null || !professionalId.equals(currentUserId))) {
            throw new AccessDeniedException("Can only view own patients");
        }
        
        ListPatientsQuery query = new ListPatientsQuery(
            professionalId, status, search, pageable);
        
        Page<Patient> patients = listPatientsUseCase.list(query);
        Page<PatientResponse> response = patients.map(mapper::toResponse);
        
        return ResponseEntity.ok(response);
    }
    
    // GET /{id}, PUT /{id}, DELETE /{id}
}
```

---

### 6️⃣ Tests

#### Tarea 6.1: Tests Unitarios de Dominio
**Estimación:** 2 horas

```java
class PatientTest {
    
    @Test
    void shouldCreateValidPatient() {
        // GIVEN
        // WHEN
        // THEN
    }
    
    @Test
    void shouldThrowExceptionWhenFirstNameIsNull() {
        // GIVEN
        // WHEN & THEN
        assertThrows(IllegalArgumentException.class, () -> {
            Patient.builder()
                .lastName("Doe")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(Gender.MALE)
                .assignedProfessionalId(UUID.randomUUID())
                .createdBy(UUID.randomUUID())
                .build();
        });
    }
    
    @Test
    void shouldCalculateAgeCorrectly() {
        // Test
    }
    
    @Test
    void shouldDeactivatePatient() {
        // Test
    }
}
```

#### Tarea 6.2: Tests de Servicio
**Estimación:** 3 horas

```java
@ExtendWith(MockitoExtension.class)
class PatientServiceTest {
    
    @Mock
    private PatientRepositoryPort patientRepository;
    
    @Mock
    private AuditService auditService;
    
    @InjectMocks
    private PatientService patientService;
    
    @Test
    void shouldCreatePatient() {
        // GIVEN
        CreatePatientCommand command = new CreatePatientCommand(...);
        Patient patient = Patient.builder()...build();
        when(patientRepository.save(any())).thenReturn(patient);
        
        // WHEN
        Patient result = patientService.create(command);
        
        // THEN
        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo(command.firstName());
        verify(patientRepository).save(any());
        verify(auditService).log(eq(AuditAction.PATIENT_CREATED), any(), any());
    }
    
    // Más tests...
}
```

#### Tarea 6.3: Tests de Integración
**Estimación:** 3 horas

```java
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.profiles.active=test")
class PatientControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    @WithMockUser(authorities = "CLINICAL_PATIENT_CREATE")
    void shouldCreatePatient() throws Exception {
        // GIVEN
        CreatePatientRequest request = new CreatePatientRequest(...);
        
        // WHEN & THEN
        mockMvc.perform(post("/api/v1/clinical/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.firstName").value(request.firstName()));
    }
    
    @Test
    @WithMockUser(authorities = "CLINICAL_PATIENT_READ_OWN")
    void profesionalShouldOnlyViewOwnPatients() throws Exception {
        // Test RBAC
    }
}
```

---

## 📊 Checklist de Completitud

### Base de Datos
- [ ] V6__create_patients_table.sql creado y probado
- [ ] V13__insert_clinical_roles.sql creado
- [ ] V14__insert_clinical_permissions.sql creado
- [ ] Migraciones ejecutadas sin errores

### Dominio
- [ ] Value objects creados (Gender, PatientStatus, Address, EmergencyContact)
- [ ] Modelo Patient con builder y validaciones
- [ ] PatientNotFoundException creada
- [ ] Tests unitarios de Patient (>90% cobertura)

### Aplicación
- [ ] Puertos de entrada definidos (CreatePatientUseCase, etc.)
- [ ] Puerto de salida PatientRepositoryPort
- [ ] PatientService implementado con todos los casos de uso
- [ ] Tests unitarios de PatientService (>80% cobertura)
- [ ] Integración con AuditService

### Infraestructura
- [ ] PatientEntity con anotaciones JPA
- [ ] JpaPatientRepository con queries custom
- [ ] PatientPersistenceMapper con MapStruct
- [ ] PatientRepositoryAdapter
- [ ] Tests de repositorio

### Interfaces
- [ ] DTOs request/response
- [ ] PatientRestMapper
- [ ] PatientController con RBAC
- [ ] Swagger/OpenAPI documentation
- [ ] Tests de integración del controller

### Seguridad
- [ ] RBAC implementado correctamente
- [ ] Tests de permisos (profesional solo ve sus pacientes)
- [ ] Tests de acceso denegado

### Documentación
- [ ] JavaDoc en clases principales
- [ ] README actualizado
- [ ] Ejemplos en Bruno collection
- [ ] API docs actualizadas

---

## 🎯 Criterios de Aceptación

1. ✅ Un PROFESIONAL puede crear pacientes asignados a sí mismo
2. ✅ Un PROFESIONAL solo ve SUS pacientes en la lista
3. ✅ Un ADMIN ve TODOS los pacientes
4. ✅ Un ASISTENTE ve todos los pacientes pero sin historia clínica completa
5. ✅ Paginación y búsqueda funcionan correctamente
6. ✅ Todas las operaciones se auditan
7. ✅ Tests pasan con >75% cobertura
8. ✅ API documentada en Swagger
9. ✅ Sin errores de compilación
10. ✅ Code review aprobado

---

## 🚀 Entregables

1. **Código:**
   - 15-20 archivos Java nuevos
   - 3 migraciones SQL
   - 10-15 tests

2. **Documentación:**
   - JavaDoc completo
   - Ejemplos en Bruno
   - API docs actualizadas

3. **Demo:**
   - Crear paciente via API
   - Listar pacientes (RBAC funcional)
   - Búsqueda y paginación

---

**¡Listo para comenzar el desarrollo! 🎉**
