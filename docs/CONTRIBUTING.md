# 🤝 Guía de Contribución - Core Backend

Bienvenido al proyecto Core Backend. Esta guía te ayudará a entender cómo contribuir efectivamente manteniendo la calidad y arquitectura del proyecto.

---

## 📋 Tabla de Contenidos

- [Principios del Proyecto](#-principios-del-proyecto)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Reglas de Arquitectura](#-reglas-de-arquitectura)
- [Cómo Agregar Nuevas Funcionalidades](#-cómo-agregar-nuevas-funcionalidades)
- [Estándares de Código](#-estándares-de-código)
- [Testing Requerido](#-testing-requerido)
- [Documentación](#-documentación)
- [Proceso de Contribución](#-proceso-de-contribución)

---

## 🎯 Principios del Proyecto

Este proyecto sigue estrictamente:

### 1. Arquitectura Hexagonal
- ✅ **Domain** no depende de nadie
- ✅ **Application** solo depende de Domain
- ✅ **Infrastructure** implementa puertos de Application
- ✅ **Interfaces** usa Application y Domain

### 2. SOLID Principles
- **S**ingle Responsibility - Una clase, una responsabilidad
- **O**pen/Closed - Abierto a extensión, cerrado a modificación
- **L**iskov Substitution - Las implementaciones son intercambiables
- **I**nterface Segregation - Interfaces pequeñas y específicas
- **D**ependency Inversion - Depender de abstracciones, no de implementaciones

### 3. Clean Code
- Nombres descriptivos
- Funciones pequeñas (< 20 líneas idealmente)
- Comentarios solo cuando sea necesario
- No código muerto
- No magic numbers

### 4. Testing
- Cobertura mínima: 90%
- Tests unitarios para lógica de negocio
- Tests de integración para flujos completos
- Tests BDD para casos de uso importantes

---

## 📁 Estructura del Proyecto

```
src/main/java/com/mx/core/
├── domain/                    ← NUNCA depende de frameworks
│   └── model/                 ← Entidades y Value Objects
│       ├── User.java
│       ├── Role.java
│       └── UserStatus.java
│
├── application/               ← Casos de uso y puertos
│   ├── port/
│   │   ├── in/               ← Interfaces de casos de uso
│   │   │   ├── AuthUseCase.java
│   │   │   └── UserUseCase.java
│   │   └── out/              ← Interfaces de repositorios
│   │       ├── UserRepositoryPort.java
│   │       └── PasswordHasherPort.java
│   ├── service/              ← Implementaciones de casos de uso
│   │   ├── auth/
│   │   │   └── AuthService.java
│   │   └── user/
│   │       └── UserService.java
│   └── common/               ← DTOs compartidos
│
├── infrastructure/            ← Implementaciones técnicas
│   ├── persistence/
│   │   ├── adapter/          ← Adaptadores de repositorios
│   │   ├── jpa/
│   │   │   ├── entity/       ← Entidades JPA (NO domain)
│   │   │   └── repository/   ← Spring Data repositories
│   │   └── mapper/           ← Entity ↔ Domain
│   ├── security/             ← Implementaciones de seguridad
│   ├── observability/        ← Logging, metrics
│   └── config/               ← Configuración de Spring
│
└── interfaces/                ← Puntos de entrada
    ├── rest/
    │   ├── controller/       ← REST Controllers
    │   └── dto/              ← DTOs de request/response
    ├── security/             ← Filtros JWT
    ├── exception/            ← Exception handlers
    ├── config/               ← Config web (CORS, OpenAPI)
    └── bootstrap/            ← Seeds y startup
```

---

## 🏛️ Reglas de Arquitectura

### ❌ Prohibido

1. **NO importar Spring en Domain:**
   ```java
   // ❌ MAL
   package com.mx.core.domain.model;
   import org.springframework.stereotype.Component;  // PROHIBIDO
   ```

2. **NO usar @Service en Application:**
   ```java
   // ❌ MAL
   package com.mx.core.application.service;
   import org.springframework.stereotype.Service;  // Usar solo en config
   ```

3. **NO mezclar Domain y JPA Entities:**
   ```java
   // ❌ MAL
   @Entity  // JPA
   public class User {  // Domain
       // Mezcla domain con JPA
   }
   ```

4. **NO acceder directamente a repositorios desde Controllers:**
   ```java
   // ❌ MAL
   @RestController
   public class UserController {
       private final UserJpaRepository repo;  // PROHIBIDO
   }
   ```

### ✅ Correcto

1. **Domain puro sin anotaciones:**
   ```java
   // ✅ BIEN
   package com.mx.core.domain.model;
   
   public class User {
       private UUID id;
       private String email;
       
       public void activate() { /* lógica de dominio */ }
   }
   ```

2. **Application con puertos:**
   ```java
   // ✅ BIEN
   package com.mx.core.application.service;
   
   public class UserService implements UserUseCase {
       private final UserRepositoryPort repository;  // Puerto
       
       public UserService(UserRepositoryPort repository) {
           this.repository = repository;
       }
   }
   ```

3. **Separación Domain/Entity:**
   ```java
   // ✅ BIEN - Domain
   package com.mx.core.domain.model;
   public class User { /* sin anotaciones JPA */ }
   
   // ✅ BIEN - JPA Entity
   package com.mx.core.infrastructure.persistence.jpa.entity;
   @Entity
   public class UserEntity { /* con anotaciones JPA */ }
   
   // ✅ BIEN - Mapper
   public class UserMapper {
       User toDomain(UserEntity entity) { /* ... */ }
       UserEntity toEntity(User domain) { /* ... */ }
   }
   ```

4. **Controllers usan casos de uso:**
   ```java
   // ✅ BIEN
   @RestController
   public class UserController {
       private final UserUseCase userUseCase;  // Puerto de entrada
   }
   ```

---

## 🚀 Cómo Agregar Nuevas Funcionalidades

### Ejemplo: Agregar Gestión de Productos

#### 1. Crear el Modelo de Dominio

```java
// src/main/java/com/mx/core/domain/model/Product.java
package com.mx.core.domain.model;

public class Product {
    private UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private ProductStatus status;
    
    // Constructor, getters, builder
    
    public void activate() {
        this.status = ProductStatus.ACTIVE;
    }
    
    public boolean isAvailable() {
        return this.status == ProductStatus.ACTIVE && this.price.compareTo(BigDecimal.ZERO) > 0;
    }
}
```

#### 2. Crear el Puerto de Salida (Repository)

```java
// src/main/java/com/mx/core/application/port/out/ProductRepositoryPort.java
package com.mx.core.application.port.out;

public interface ProductRepositoryPort {
    Optional<Product> findById(UUID id);
    List<Product> findAll();
    Product save(Product product);
    void deleteById(UUID id);
}
```

#### 3. Crear el Puerto de Entrada (Use Case)

```java
// src/main/java/com/mx/core/application/port/in/ProductUseCase.java
package com.mx.core.application.port.in;

public interface ProductUseCase {
    Product create(CreateProductCommand cmd);
    Product getById(UUID id);
    List<Product> getAll();
    Product update(UUID id, UpdateProductCommand cmd);
    void delete(UUID id);
}
```

#### 4. Crear Commands (DTOs)

```java
// src/main/java/com/mx/core/application/port/in/CreateProductCommand.java
package com.mx.core.application.port.in;

public record CreateProductCommand(
    String name,
    String description,
    BigDecimal price
) {
    public CreateProductCommand {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
    }
}
```

#### 5. Implementar el Servicio

```java
// src/main/java/com/mx/core/application/service/product/ProductService.java
package com.mx.core.application.service.product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService implements ProductUseCase {
    
    private final ProductRepositoryPort productRepository;
    
    public ProductService(ProductRepositoryPort productRepository) {
        this.productRepository = productRepository;
    }
    
    @Override
    public Product create(CreateProductCommand cmd) {
        Product product = Product.builder()
            .id(UUID.randomUUID())
            .name(cmd.name())
            .description(cmd.description())
            .price(cmd.price())
            .status(ProductStatus.ACTIVE)
            .build();
        
        return productRepository.save(product);
    }
    
    @Override
    public Product getById(UUID id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));
    }
    
    // ... otros métodos
}
```

#### 6. Crear Entity JPA

```java
// src/main/java/com/mx/core/infrastructure/persistence/jpa/entity/ProductEntity.java
package com.mx.core.infrastructure.persistence.jpa.entity;

@Entity
@Table(name = "products")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class ProductEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(nullable = false)
    private String status;
}
```

#### 7. Crear JPA Repository

```java
// src/main/java/com/mx/core/infrastructure/persistence/jpa/repository/ProductJpaRepository.java
package com.mx.core.infrastructure.persistence.jpa.repository;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, UUID> {
    List<ProductEntity> findByStatus(String status);
}
```

#### 8. Crear Mapper

```java
// src/main/java/com/mx/core/infrastructure/persistence/mapper/ProductMapper.java
package com.mx.core.infrastructure.persistence.mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    
    Product toDomain(ProductEntity entity);
    ProductEntity toEntity(Product domain);
    
    default ProductStatus mapStatus(String status) {
        return ProductStatus.valueOf(status);
    }
    
    default String mapStatus(ProductStatus status) {
        return status.name();
    }
}
```

#### 9. Crear Adaptador de Repository

```java
// src/main/java/com/mx/core/infrastructure/persistence/adapter/ProductRepositoryAdapter.java
package com.mx.core.infrastructure.persistence.adapter;

@Component
public class ProductRepositoryAdapter implements ProductRepositoryPort {
    
    private final ProductJpaRepository jpaRepository;
    private final ProductMapper mapper;
    
    public ProductRepositoryAdapter(ProductJpaRepository jpaRepository, ProductMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }
    
    @Override
    public Optional<Product> findById(UUID id) {
        return jpaRepository.findById(id)
            .map(mapper::toDomain);
    }
    
    @Override
    public Product save(Product product) {
        ProductEntity entity = mapper.toEntity(product);
        ProductEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
    
    // ... otros métodos
}
```

#### 10. Crear Controller

```java
// src/main/java/com/mx/core/interfaces/rest/controller/ProductController.java
package com.mx.core.interfaces.rest.controller;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    
    private final ProductUseCase productUseCase;
    
    public ProductController(ProductUseCase productUseCase) {
        this.productUseCase = productUseCase;
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDetailResponse> create(@RequestBody @Valid CreateProductRequest request) {
        CreateProductCommand cmd = new CreateProductCommand(
            request.name(),
            request.description(),
            request.price()
        );
        
        Product product = productUseCase.create(cmd);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ProductDetailResponse.fromDomain(product));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductDetailResponse> getById(@PathVariable UUID id) {
        Product product = productUseCase.getById(id);
        return ResponseEntity.ok(ProductDetailResponse.fromDomain(product));
    }
    
    // ... otros endpoints
}
```

#### 11. Crear DTOs de Request/Response

```java
// src/main/java/com/mx/core/interfaces/rest/dto/CreateProductRequest.java
package com.mx.core.interfaces.rest.dto;

public record CreateProductRequest(
    @NotBlank String name,
    String description,
    @NotNull @Positive BigDecimal price
) {}

// src/main/java/com/mx/core/interfaces/rest/dto/ProductDetailResponse.java
public record ProductDetailResponse(
    UUID id,
    String name,
    String description,
    BigDecimal price,
    String status
) {
    public static ProductDetailResponse fromDomain(Product product) {
        return new ProductDetailResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            product.getStatus().name()
        );
    }
}
```

#### 12. Crear Migración Flyway

```sql
-- src/main/resources/db/migration/V5__create_products_table.sql
CREATE TABLE products (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_products_status ON products(status);
```

#### 13. Escribir Tests

```java
// src/test/java/com/mx/core/application/service/product/ProductServiceTest.java
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    
    @Mock
    private ProductRepositoryPort repository;
    
    private ProductService service;
    
    @BeforeEach
    void setUp() {
        service = new ProductService(repository);
    }
    
    @Test
    void create_withValidCommand_returnsProduct() {
        // Given
        CreateProductCommand cmd = new CreateProductCommand(
            "Laptop",
            "Gaming laptop",
            new BigDecimal("1500.00")
        );
        
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        
        // When
        Product result = service.create(cmd);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Laptop");
        assertThat(result.getPrice()).isEqualByComparingTo("1500.00");
        verify(repository).save(any());
    }
}
```

---

## 📝 Estándares de Código

### Naming Conventions

```java
// Clases
public class UserService { }           // PascalCase
public class JwtTokenProvider { }

// Métodos
public void createUser() { }           // camelCase
public User findByEmail() { }

// Variables
private String userName;               // camelCase
private final UserRepository userRepo;

// Constantes
private static final int MAX_ATTEMPTS = 5;  // UPPER_SNAKE_CASE

// Packages
package com.mx.core.domain.model;     // lowercase
```

### Formato de Código

```java
// ✅ BIEN: Constructor injection
public class MyService {
    private final MyRepository repository;
    
    public MyService(MyRepository repository) {
        this.repository = repository;
    }
}

// ❌ MAL: Field injection
public class MyService {
    @Autowired
    private MyRepository repository;  // Evitar
}

// ✅ BIEN: Records para DTOs
public record CreateUserCommand(String email, String password) { }

// ❌ MAL: Class con getters/setters para DTOs simples
public class CreateUserCommand {
    private String email;
    private String password;
    // ... getters/setters
}

// ✅ BIEN: Validación en constructores de records
public record CreateUserCommand(String email, String password) {
    public CreateUserCommand {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
    }
}
```

---

## 🧪 Testing Requerido

### Para Cada Nueva Funcionalidad

1. **Test Unitario del Service** (OBLIGATORIO)
   ```java
   @Test
   void methodName_withCondition_expectedResult() {
       // Given - When - Then
   }
   ```

2. **Test de Integración del Controller** (RECOMENDADO)
   ```java
   @SpringBootTest
   @AutoConfigureMockMvc
   class MyControllerIntegrationTest {
       @Test
       void endpoint_withValidData_returns200() { }
   }
   ```

3. **Feature BDD para flujos importantes** (OPCIONAL)
   ```gherkin
   Feature: Product Management
     Scenario: Create product successfully
       Given an admin user is authenticated
       When they create a product with valid data
       Then the product is created successfully
   ```

### Mínimo de Cobertura

- **Nuevos servicios:** 90%+
- **Nuevos controllers:** 75%+
- **Domain logic:** 100%

---

## 📚 Documentación

### JavaDoc Requerido

```java
/**
 * Servicio que gestiona productos del catálogo.
 * 
 * <p>Este servicio implementa las operaciones CRUD de productos
 * y valida reglas de negocio como:
 * <ul>
 *   <li>Precio debe ser mayor a cero</li>
 *   <li>Nombre es obligatorio y único</li>
 *   <li>Solo admins pueden crear/editar productos</li>
 * </ul>
 * 
 * @author Your Name
 * @version 1.0
 * @since 1.0
 */
public class ProductService implements ProductUseCase {
    
    /**
     * Crea un nuevo producto en el catálogo.
     * 
     * @param cmd Comando con datos del producto a crear
     * @return Producto creado con ID asignado
     * @throws ProductDuplicateException si ya existe un producto con ese nombre
     * @throws IllegalArgumentException si los datos son inválidos
     */
    public Product create(CreateProductCommand cmd) {
        // ...
    }
}
```

### Actualizar README cuando:

- Agregas un módulo nuevo
- Cambias configuración importante
- Agregas nuevas variables de entorno
- Cambias el flujo de autenticación

---

## 🔄 Proceso de Contribución

### 1. Crear Branch

```bash
git checkout -b feature/product-management
git checkout -b fix/login-validation
git checkout -b docs/update-readme
```

### 2. Desarrollar Siguiendo TDD

```bash
# 1. Escribir test
# 2. Ver que falla (red)
# 3. Implementar mínimo para pasar (green)
# 4. Refactorizar (refactor)
# 5. Repetir
```

### 3. Ejecutar Tests Localmente

```bash
./gradlew clean test
./gradlew jacocoTestReport

# Verificar cobertura
open build/reports/jacoco/test/html/index.html
```

### 4. Commit con Mensajes Descriptivos

```bash
git commit -m "feat: add product management CRUD"
git commit -m "fix: validate email format in login"
git commit -m "docs: update QUICKSTART with new endpoints"
git commit -m "test: add integration tests for products"
```

### 5. Push y Pull Request

```bash
git push origin feature/product-management
```

### 6. Checklist del PR

- [ ] Tests pasan localmente
- [ ] Cobertura >90%
- [ ] Documentación actualizada
- [ ] Sin warnings de compilación
- [ ] Arquitectura hexagonal respetada
- [ ] JavaDoc en clases principales
- [ ] Sin código comentado
- [ ] Sin TODOs sin issue asociado

---

## ✅ Checklist de Calidad

Antes de hacer commit, verifica:

- [ ] ✅ Arquitectura hexagonal respetada (no imports prohibidos)
- [ ] ✅ Tests escritos y pasando
- [ ] ✅ Cobertura >90% en nuevas clases
- [ ] ✅ JavaDoc en clases públicas
- [ ] ✅ Sin anotaciones de Spring en Domain
- [ ] ✅ Inyección por constructor
- [ ] ✅ Records para DTOs simples
- [ ] ✅ Validaciones en constructores
- [ ] ✅ Excepciones de negocio custom
- [ ] ✅ Logs con nivel apropiado
- [ ] ✅ Sin passwords o secretos hardcoded
- [ ] ✅ Migraciones Flyway si hay cambios en BD

---

## 🚫 Anti-Patrones a Evitar

### 1. God Classes

```java
// ❌ MAL: Clase que hace todo
public class UserService {
    public void createUser() { }
    public void sendEmail() { }
    public void generateReport() { }
    public void processPayment() { }
}

// ✅ BIEN: Responsabilidades separadas
public class UserService { public void createUser() { } }
public class EmailService { public void sendEmail() { } }
public class ReportService { public void generateReport() { } }
```

### 2. Anemic Domain

```java
// ❌ MAL: Dominio sin lógica
public class User {
    private String status;
    // solo getters/setters
}

// ✅ BIEN: Dominio con comportamiento
public class User {
    private UserStatus status;
    
    public void activate() {
        if (this.status == UserStatus.PENDING) {
            this.status = UserStatus.ACTIVE;
        }
    }
}
```

### 3. Magic Numbers

```java
// ❌ MAL
if (attempts > 5) { }

// ✅ BIEN
private static final int MAX_LOGIN_ATTEMPTS = 5;
if (attempts > MAX_LOGIN_ATTEMPTS) { }
```

---

## 📖 Recursos Recomendados

- [Clean Code - Robert C. Martin](https://www.amazon.com/Clean-Code-Handbook-Software-Craftsmanship/dp/0132350882)
- [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/)
- [Domain-Driven Design - Eric Evans](https://www.amazon.com/Domain-Driven-Design-Tackling-Complexity-Software/dp/0321125215)
- [Effective Java - Joshua Bloch](https://www.amazon.com/Effective-Java-Joshua-Bloch/dp/0134685997)

---

## ❓ FAQ

**P: ¿Puedo usar @Autowired en lugar de inyección por constructor?**  
R: No. Usa siempre inyección por constructor para facilitar testing y hacer explícitas las dependencias.

**P: ¿Dónde pongo la lógica de validación?**  
R: Validaciones de dominio en el Domain. Validaciones de formato en constructores de Commands/Records.

**P: ¿Puedo usar Spring en Domain?**  
R: No. Domain debe ser puro Java sin dependencias de frameworks.

**P: ¿Necesito tests para DTOs?**  
R: No si son solo records sin lógica. Sí si tienen validaciones complejas.

**P: ¿Cuándo crear una nueva capa/package?**  
R: Solo cuando hay un grupo cohesivo de clases con responsabilidad clara.

---

**¿Dudas?** Revisa la [documentación](README.md) o pregunta al equipo.

**¡Gracias por contribuir! 🚀**
