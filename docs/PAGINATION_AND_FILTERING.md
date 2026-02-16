# Paginación y Filtrado Estandarizado

## 📋 Índice

- [Introducción](#introducción)
- [Conceptos Clave](#conceptos-clave)
- [Componentes](#componentes)
- [Uso Básico](#uso-básico)
- [Ejemplos Avanzados](#ejemplos-avanzados)
- [Mejores Prácticas](#mejores-prácticas)
- [Testing](#testing)

## Introducción

Sistema estandarizado para paginación, ordenamiento y filtrado de datos en APIs REST. Proporciona DTOs reutilizables, conversión automática a Spring Data Pageable, y respuestas consistentes.

### Características

- ✅ **Paginación estándar** con validación (max 100 items)
- ✅ **Sorting múltiple** con dirección ASC/DESC
- ✅ **Filtrado flexible** con operadores (EQUALS, CONTAINS, GT, LT, IN, etc.)
- ✅ **Respuesta unificada** con metadatos (total, páginas, flags)
- ✅ **Integración Spring Data** conversión automática a Pageable
- ✅ **Type-safe** usando Records de Java 21
- ✅ **Validación built-in** con Bean Validation

## Conceptos Clave

### PageRequest

Parámetros de paginación en requests.

```java
public record PageRequest(
    @Min(0) Integer page,           // 0-based page number
    @Min(1) @Max(100) Integer size  // Page size (1-100)
)
```

### PageResponse

Respuesta estándar para endpoints paginados.

```java
public record PageResponse<T>(
    List<T> content,        // Datos de la página
    PageMetadata page       // Metadatos de paginación
)
```

### PageMetadata

Información sobre la paginación.

```java
public record PageMetadata(
    int number,             // Página actual (0-based)
    int size,               // Tamaño de página
    long totalElements,     // Total de elementos
    int totalPages,         // Total de páginas
    boolean first,          // Es primera página
    boolean last,           // Es última página
    boolean empty           // Sin contenido
)
```

### SortRequest

Ordenamiento con múltiples campos.

```java
public record SortRequest(
    List<SortField> fields  // Campos de ordenamiento
)
```

### FilterRequest

Filtrado con múltiples criterios.

```java
public record FilterRequest(
    List<FilterCriteria> criteria  // Criterios de filtrado
)
```

## Componentes

### 1. Paginación

```
application/common/pagination/
├── PageRequest.java           // Request con page y size
├── PageResponse.java          // Response con content y metadata
├── PageMetadata.java          // Metadatos (total, pages, flags)
└── PageableFilterRequest.java // Combina paginación + sort + filter
```

### 2. Sorting

```
application/common/pagination/
├── SortRequest.java           // Request con lista de campos
└── SortField.java             // Campo individual con dirección
```

### 3. Filtrado

```
application/common/filter/
├── FilterRequest.java         // Request con lista de criterios
├── FilterCriteria.java        // Criterio individual
└── FilterOperator.java        // Enum de operadores
```

## Uso Básico

### 1. Paginación Simple

**Controller:**
```java
@GetMapping("/users")
public ResponseEntity<PageResponse<UserDTO>> listUsers(
    @RequestParam(required = false) Integer page,
    @RequestParam(required = false) Integer size
) {
    PageRequest pageRequest = new PageRequest(page, size);
    
    // Convertir a Spring Data Pageable
    Pageable pageable = pageRequest.toPageable();
    
    // Obtener datos del repositorio
    Page<User> usersPage = userRepository.findAll(pageable);
    
    // Convertir a PageResponse
    PageResponse<UserDTO> response = PageResponse.of(usersPage)
        .map(this::toDTO);  // Transformar entidades a DTOs
    
    return ResponseEntity.ok(response);
}
```

**Request:**
```bash
GET /api/v1/users?page=0&size=20
```

**Response:**
```json
{
  "content": [
    {"id": 1, "name": "John Doe", "email": "john@example.com"},
    {"id": 2, "name": "Jane Smith", "email": "jane@example.com"}
  ],
  "page": {
    "number": 0,
    "size": 20,
    "totalElements": 50,
    "totalPages": 3,
    "first": true,
    "last": false,
    "empty": false
  }
}
```

### 2. Paginación con Sorting

**Controller:**
```java
@GetMapping("/users")
public ResponseEntity<PageResponse<UserDTO>> listUsers(
    @RequestParam(required = false) Integer page,
    @RequestParam(required = false) Integer size,
    @RequestParam(required = false) List<String> sort
) {
    PageRequest pageRequest = new PageRequest(page, size);
    SortRequest sortRequest = SortRequest.parse(sort);
    
    Pageable pageable = pageRequest.toPageable(sortRequest);
    
    Page<User> usersPage = userRepository.findAll(pageable);
    PageResponse<UserDTO> response = PageResponse.of(usersPage)
        .map(this::toDTO);
    
    return ResponseEntity.ok(response);
}
```

**Request:**
```bash
# Ordenar por nombre ascendente
GET /api/v1/users?page=0&size=20&sort=name,asc

# Ordenar por múltiples campos
GET /api/v1/users?page=0&size=20&sort=name,asc&sort=createdAt,desc
```

### 3. Paginación con Filtrado

**Controller:**
```java
@GetMapping("/users")
public ResponseEntity<PageResponse<UserDTO>> listUsers(
    @RequestParam(required = false) Integer page,
    @RequestParam(required = false) Integer size,
    @RequestParam(required = false) List<String> sort,
    @RequestParam(required = false) String status,
    @RequestParam(required = false) String search
) {
    PageRequest pageRequest = new PageRequest(page, size);
    SortRequest sortRequest = SortRequest.parse(sort);
    
    // Construir filtros
    FilterRequest filterRequest = FilterRequest.empty();
    if (status != null) {
        filterRequest = filterRequest.and("status", FilterOperator.EQUALS, status);
    }
    if (search != null) {
        filterRequest = filterRequest.and("name", FilterOperator.CONTAINS, search);
    }
    
    Pageable pageable = pageRequest.toPageable(sortRequest);
    
    // En un servicio real, aplicarías los filtros con Specifications
    Page<User> usersPage = userService.findWithFilters(pageable, filterRequest);
    
    PageResponse<UserDTO> response = PageResponse.of(usersPage).map(this::toDTO);
    
    return ResponseEntity.ok(response);
}
```

**Request:**
```bash
# Filtrar y paginar
GET /api/v1/users?page=0&size=20&status=ACTIVE&search=john
```

## Ejemplos Avanzados

### 1. Request Completo en Body

Para búsquedas avanzadas, puedes recibir todo en el body:

**Controller:**
```java
@PostMapping("/users/search")
public ResponseEntity<PageResponse<UserDTO>> searchUsers(
    @RequestBody PageableFilterRequest request
) {
    Pageable pageable = request.toPageable();
    
    Page<User> usersPage = userService.search(pageable, request.filter());
    
    PageResponse<UserDTO> response = PageResponse.of(usersPage)
        .map(this::toDTO);
    
    return ResponseEntity.ok(response);
}
```

**Request:**
```json
POST /api/v1/users/search
{
  "page": {
    "page": 0,
    "size": 20
  },
  "sort": {
    "fields": [
      {"field": "name", "direction": "ASC"},
      {"field": "createdAt", "direction": "DESC"}
    ]
  },
  "filter": {
    "criteria": [
      {"field": "status", "operator": "EQUALS", "value": "ACTIVE"},
      {"field": "name", "operator": "CONTAINS", "value": "John"},
      {"field": "age", "operator": "GREATER_THAN", "value": 18}
    ]
  }
}
```

### 2. Usando Spring Data Specifications

**Service con Specifications:**
```java
@Service
public class UserService {
    
    public Page<User> search(Pageable pageable, FilterRequest filter) {
        Specification<User> spec = buildSpecification(filter);
        return userRepository.findAll(spec, pageable);
    }
    
    private Specification<User> buildSpecification(FilterRequest filter) {
        if (filter.isEmpty()) {
            return null;
        }
        
        return filter.criteria().stream()
            .map(this::toSpecification)
            .reduce(Specification::and)
            .orElse(null);
    }
    
    private Specification<User> toSpecification(FilterCriteria criteria) {
        return (root, query, cb) -> {
            return switch (criteria.operator()) {
                case EQUALS -> cb.equal(root.get(criteria.field()), criteria.value());
                case CONTAINS -> cb.like(
                    cb.lower(root.get(criteria.field())),
                    "%" + criteria.value().toString().toLowerCase() + "%"
                );
                case GREATER_THAN -> cb.greaterThan(
                    root.get(criteria.field()),
                    (Comparable) criteria.value()
                );
                case LESS_THAN -> cb.lessThan(
                    root.get(criteria.field()),
                    (Comparable) criteria.value()
                );
                case IN -> root.get(criteria.field()).in((Object[]) criteria.value());
                default -> cb.conjunction();
            };
        };
    }
}
```

### 3. Builders y DSL

**Construir requests programáticamente:**
```java
// Paginación
PageRequest page = PageRequest.defaults(); // page=0, size=20
PageRequest customPage = new PageRequest(2, 50);

// Sorting
SortRequest sort = SortRequest.of("name", Sort.Direction.ASC);
SortRequest multiSort = SortRequest.of(List.of(
    SortField.asc("name"),
    SortField.desc("createdAt")
));

// Filtrado con DSL
FilterRequest filter = FilterRequest.empty()
    .and("status", FilterOperator.EQUALS, "ACTIVE")
    .and("name", FilterOperator.CONTAINS, "John")
    .and("age", FilterOperator.GREATER_THAN, 18);

// O usando métodos estáticos
FilterRequest filter2 = FilterRequest.of(List.of(
    FilterCriteria.equals("status", "ACTIVE"),
    FilterCriteria.contains("name", "John"),
    FilterCriteria.greaterThan("age", 18)
));

// Combinar todo
PageableFilterRequest request = new PageableFilterRequest(page, sort, filter);
Pageable pageable = request.toPageable();
```

## Mejores Prácticas

### 1. Valores por Defecto

Siempre usa los constructores que manejan valores por defecto:

```java
// ✅ CORRECTO - Maneja nulls automáticamente
PageRequest pageRequest = new PageRequest(page, size);

// ❌ EVITAR - Necesita validación manual
if (page == null) page = 0;
if (size == null) size = 20;
```

### 2. Límites de Paginación

El sistema limita automáticamente a 100 items por página:

```java
PageRequest pageRequest = new PageRequest(0, 500);
// size será limitado a 100 automáticamente
```

### 3. Sorting Parse

Para convertir parámetros de URL a SortRequest:

```java
// Parse automático: "name,asc" -> SortField("name", ASC)
SortRequest sort = SortRequest.parse(sortParams);

// Si sortParams es null o vacío, retorna SortRequest.empty()
```

### 4. Transformar Contenido

Usa `map()` para transformar el contenido manteniendo metadata:

```java
PageResponse<User> userPage = PageResponse.of(page);

// Transformar a DTOs
PageResponse<UserDTO> dtoPage = userPage.map(user -> new UserDTO(
    user.getId(),
    user.getName(),
    user.getEmail()
));
```

### 5. Páginas Vacías

```java
// Crear respuesta vacía preservando estructura
PageResponse<UserDTO> empty = PageResponse.empty(0, 20);

// Verificar si está vacía
if (response.page().empty()) {
    // manejar caso sin datos
}
```

## Testing

### Unit Tests

```java
@Test
void shouldCreatePageRequestWithDefaults() {
    PageRequest request = new PageRequest(null, null);
    
    assertThat(request.page()).isEqualTo(0);
    assertThat(request.size()).isEqualTo(20);
}

@Test
void shouldLimitMaxPageSize() {
    PageRequest request = new PageRequest(0, 500);
    
    assertThat(request.size()).isEqualTo(100);
}

@Test
void shouldParseSort() {
    List<String> params = List.of("name,asc", "createdAt,desc");
    SortRequest sort = SortRequest.parse(params);
    
    assertThat(sort.fields()).hasSize(2);
    assertThat(sort.fields().get(0).field()).isEqualTo("name");
    assertThat(sort.fields().get(0).direction()).isEqualTo(Sort.Direction.ASC);
}
```

### Integration Tests

```java
@SpringBootTest(webEnvironment = RANDOM_PORT)
class UserControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void shouldReturnPaginatedUsers() {
        ResponseEntity<PageResponse<UserDTO>> response = restTemplate.exchange(
            "/api/v1/users?page=0&size=10",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<>() {}
        );
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().content()).hasSize(10);
        assertThat(response.getBody().page().number()).isZero();
    }
}
```

## Operadores de Filtrado

| Operador | Descripción | Ejemplo |
|----------|-------------|---------|
| `EQUALS` | Igualdad exacta | `status = 'ACTIVE'` |
| `NOT_EQUALS` | Desigualdad | `status != 'DELETED'` |
| `CONTAINS` | Contiene texto | `name LIKE '%John%'` |
| `STARTS_WITH` | Empieza con | `email LIKE 'admin%'` |
| `ENDS_WITH` | Termina con | `email LIKE '%@gmail.com'` |
| `GREATER_THAN` | Mayor que | `age > 18` |
| `GREATER_THAN_OR_EQUAL` | Mayor o igual | `price >= 100` |
| `LESS_THAN` | Menor que | `stock < 10` |
| `LESS_THAN_OR_EQUAL` | Menor o igual | `discount <= 50` |
| `IN` | En lista | `status IN ('ACTIVE', 'PENDING')` |
| `NOT_IN` | No en lista | `role NOT IN ('GUEST')` |
| `IS_NULL` | Es nulo | `deletedAt IS NULL` |
| `IS_NOT_NULL` | No es nulo | `email IS NOT NULL` |

## Endpoints de Ejemplo

El controller `PaginationExampleController` proporciona endpoints de ejemplo:

```bash
# Paginación básica
GET /api/v1/examples/pagination/basic?page=0&size=10

# Con sorting
GET /api/v1/examples/pagination/sorted?page=0&size=10&sort=name,asc

# Con filtrado
GET /api/v1/examples/pagination/filtered?page=0&size=10&status=ACTIVE&search=Item

# Búsqueda avanzada (POST)
POST /api/v1/examples/pagination/advanced
Content-Type: application/json
{
  "page": {"page": 0, "size": 20},
  "sort": {"fields": [{"field": "name", "direction": "ASC"}]},
  "filter": {"criteria": [{"field": "status", "operator": "EQUALS", "value": "ACTIVE"}]}
}
```

## Resumen

✅ **PageRequest** - Paginación con defaults (page=0, size=20, max=100)  
✅ **PageResponse** - Respuesta con content + metadata  
✅ **SortRequest** - Sorting múltiple con parse automático  
✅ **FilterRequest** - Filtrado con operadores extensibles  
✅ **PageableFilterRequest** - Todo en uno para búsquedas avanzadas  
✅ **Integración Spring Data** - Conversión directa a Pageable  
✅ **Type-safe** - Records inmutables de Java 21  
✅ **Validación automática** - Bean Validation en DTOs  

---

**Siguiente paso:** Implementar Cache Strategy con Spring Cache + Redis
