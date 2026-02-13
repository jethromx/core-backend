# 🧪 Guía de Testing - Core Backend

Esta guía documenta la estrategia de testing del proyecto, cómo ejecutar tests y cómo mantener alta cobertura.

---

## 📋 Tabla de Contenidos

- [Estrategia de Testing](#-estrategia-de-testing)
- [Tipos de Tests](#-tipos-de-tests)
- [Ejecutar Tests](#-ejecutar-tests)
- [Cobertura de Código](#-cobertura-de-código)
- [Tests Unitarios](#-tests-unitarios)
- [Tests BDD con Cucumber](#-tests-bdd-con-cucumber)
- [Tests de Integración](#-tests-de-integración)
- [Escribir Nuevos Tests](#-escribir-nuevos-tests)
- [Buenas Prácticas](#-buenas-prácticas)

---

## 🎯 Estrategia de Testing

El proyecto implementa una estrategia de testing multicapa:

```
┌─────────────────────────────────────┐
│   Tests E2E (Cucumber BDD)         │  ← Comportamiento completo
│   Features escritos en Gherkin     │
├─────────────────────────────────────┤
│   Tests de Integración             │  ← Controllers + Services + BD
│   Spring Boot Test Context         │
├─────────────────────────────────────┤
│   Tests Unitarios                  │  ← Lógica de negocio aislada
│   JUnit 5 + Mockito               │
└─────────────────────────────────────┘
```

### Objetivos

- ✅ **Cobertura >90%** (configurado en Jacoco)
- ✅ Tests rápidos y confiables
- ✅ Tests legibles y mantenibles
- ✅ Separación clara entre tipos de tests
- ✅ Feedback rápido para desarrolladores

---

## 🧩 Tipos de Tests

### 1. Tests Unitarios (JUnit 5 + Mockito)

**Objetivo:** Probar lógica de negocio en aislamiento

**Ubicación:** `src/test/java/com/mx/core/application/service/**/*Test.java`

**Características:**
- ⚡ Muy rápidos (sin Spring context)
- 🎯 Enfocados en una clase/método
- 🧱 Usan mocks para dependencias
- ✅ Alta cobertura de casos edge

**Ejemplos:**
- `AuthServiceTest.java`
- `UserServiceTest.java`
- `RoleServiceTest.java`
- `JwtTokenProviderTest.java`

### 2. Tests BDD (Cucumber)

**Objetivo:** Validar comportamiento desde perspectiva del usuario

**Ubicación:** `src/test/resources/features/**/*.feature`

**Características:**
- 📖 Escritos en lenguaje natural (Gherkin)
- 🔄 Tests de flujos completos
- 🌐 Incluyen capa REST
- ✅ Validación end-to-end

**Ejemplos:**
- `autenticacion.feature`
- `jwt.feature`

### 3. Tests de Integración

**Objetivo:** Validar integración entre capas

**Ubicación:** `src/test/java/com/mx/core/**/*IntegrationTest.java`

**Características:**
- 🔌 Levanta Spring context completo
- 🗄️ Usa base de datos de prueba
- 🌐 Prueba controllers + services + repositories
- 📊 Validación de transacciones

---

## 🚀 Ejecutar Tests

### Todos los Tests

```bash
./gradlew test
```

### Solo Tests Unitarios

```bash
./gradlew test --tests '*Test'
```

### Solo Tests BDD (Cucumber)

```bash
./gradlew test --tests '*CucumberTest'
```

### Test Específico

```bash
./gradlew test --tests 'com.mx.core.application.service.auth.AuthServiceTest'
```

### Método Específico

```bash
./gradlew test --tests 'com.mx.core.application.service.auth.AuthServiceTest.login_withValidCredentials_returnsTokens'
```

### Con Salida Detallada

```bash
./gradlew test --info
```

### Ejecutar en Modo Watch (continuo)

```bash
./gradlew test --continuous
```

### Limpiar y Re-ejecutar

```bash
./gradlew clean test
```

---

## 📊 Cobertura de Código

### Generar Reporte de Cobertura

```bash
./gradlew test jacocoTestReport
```

### Ver Reporte HTML

```bash
open build/reports/jacoco/test/html/index.html
```

O en Windows:

```cmd
start build\reports\jacoco\test\html\index.html
```

### Verificar Meta de Cobertura

```bash
./gradlew jacocoTestCoverageVerification
```

**Meta configurada:** 90% de cobertura

Si no se cumple, el build falla.

### Exclusiones de Cobertura

El proyecto excluye de cobertura (ver `build.gradle`):

```gradle
exclude: [
    '**/config/**',           // Configuraciones de Spring
    '**/dto/**',              // DTOs (solo datos)
    '**/entity/**',           // Entidades JPA
    '**/CoreBackendApplication.class',  // Clase main
    '**/mapper/**Impl.class', // Mappers generados (MapStruct)
    '**/DevSeedRunner.class', // Seed de datos
    '**/port/in/**',          // Interfaces de puertos
    '**/application/common/**' // DTOs comunes
]
```

### Reporte XML (para CI/CD)

```bash
cat build/reports/jacoco/test/jacocoTestReport.xml
```

---

## �️ Configuración de Base de Datos para Tests

### Tests de Integración con H2 (Configuración Actual)

Los tests de integración usan **H2 in-memory database** en modo compatibilidad PostgreSQL:

```yaml
# application-test.yml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;MODE=PostgreSQL
    driver-class-name: org.h2.Driver
  flyway:
    enabled: true
    locations: classpath:db/migration
```

**Ventajas:**
- ✅ No requiere Docker ni PostgreSQL instalado
- ✅ Tests rápidos (base de datos en memoria)
- ✅ Migraciones Flyway se ejecutan automáticamente
- ✅ Fácil ejecución en CI/CD

**Limitaciones:**
- ⚠️ H2 no es PostgreSQL real (puede haber diferencias sutiles)
- ⚠️ Algunas features específicas de PostgreSQL no funcionan

### Tests con Testcontainers (Opcional)

El proyecto incluye configuración para **Testcontainers** para ejecutar tests contra PostgreSQL real:

**Dependencias incluidas:**
```gradle
testImplementation 'org.springframework.boot:spring-boot-testcontainers'
testImplementation 'org.testcontainers:postgresql:1.19.8'
```

**Para usar Testcontainers:**

1. Asegúrate de tener Docker Desktop corriendo
2. Remueve `@ActiveProfiles("test")` de los tests
3. Agrega `@Import(TestcontainersConfiguration.class)`:

```java
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MyIntegrationTest {
    // Tests aquí
}
```

**Ventajas:**
- ✅ Tests contra PostgreSQL real (100% compatible)
- ✅ Aislamiento completo (cada run usa BD limpia)
- ✅ Detecta problemas específicos de PostgreSQL

**Requisitos:**
- ⚠️ Requiere Docker Desktop corriendo
- ⚠️ Tests más lentos (levantar contenedores)
- ⚠️ Requiere más recursos (RAM, CPU)

### Migraciones en Tests

**Ubicación:**
- **Producción**: `src/main/resources/db/migration/`
- **Tests**: Las mismas migraciones se ejecutan automáticamente con Flyway

**Compatibilidad H2:**
Las migraciones deben ser compatibles con H2 en modo PostgreSQL:

```sql
-- ✅ Compatible con H2 y PostgreSQL
ALTER TABLE users ADD COLUMN email VARCHAR(255);
CREATE INDEX idx_users_email ON users(email);
ALTER TABLE users ALTER COLUMN email SET NOT NULL;
```

---

## �🔬 Tests Unitarios

### Estructura de un Test Unitario

```java
package com.mx.core.application.service.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepositoryPort userRepository;
    
    @Mock
    private PasswordHasherPort passwordHasher;
    
    @Mock
    private TokenProviderPort tokenProvider;
    
    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
            userRepository,
            passwordHasher,
            tokenProvider,
            refreshTokenRepository
        );
    }

    @Test
    void login_withValidCredentials_returnsTokens() {
        // Given
        String email = "user@example.com";
        String password = "password123";
        
        User user = User.builder()
            .id(UUID.randomUUID())
            .email(email)
            .passwordHash("$2a$10$hashedPassword")
            .status(UserStatus.ACTIVE)
            .build();
        
        when(userRepository.findByEmail(email))
            .thenReturn(Optional.of(user));
        when(passwordHasher.matches(password, user.getPasswordHash()))
            .thenReturn(true);
        when(tokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRoleNames()))
            .thenReturn("access-token");
        when(tokenProvider.generateRefreshToken(user.getId(), user.getEmail()))
            .thenReturn("refresh-token");

        // When
        AuthTokens result = authService.login(email, password);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.accessToken()).isEqualTo("access-token");
        assertThat(result.refreshToken()).isEqualTo("refresh-token");
        
        verify(userRepository).findByEmail(email);
        verify(passwordHasher).matches(password, user.getPasswordHash());
        verify(tokenProvider).generateAccessToken(any(), any(), any());
    }

    @Test
    void login_withInvalidEmail_throwsException() {
        // Given
        when(userRepository.findByEmail(anyString()))
            .thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> authService.login("invalid@example.com", "password"))
            .isInstanceOf(InvalidCredentialsException.class)
            .hasMessage("Invalid credentials");
    }
}
```

### Patrón Given-When-Then

```java
@Test
void testName() {
    // Given (Arrange) - Preparar el estado
    // ... setup de datos y mocks
    
    // When (Act) - Ejecutar la acción
    // ... llamar al método bajo prueba
    
    // Then (Assert) - Verificar el resultado
    // ... aserciones y verificaciones
}
```

### Assertions con AssertJ

```java
import static org.assertj.core.api.Assertions.*;

// Valores simples
assertThat(result).isEqualTo(expected);
assertThat(result).isNotNull();
assertThat(result).isTrue();

// Colecciones
assertThat(list).hasSize(3);
assertThat(list).contains("item1", "item2");
assertThat(list).isEmpty();

// Excepciones
assertThatThrownBy(() -> service.method())
    .isInstanceOf(CustomException.class)
    .hasMessage("Expected message");

// Objetos
assertThat(user)
    .extracting("email", "firstName")
    .containsExactly("user@example.com", "John");
```

### Mocking con Mockito

```java
import static org.mockito.Mockito.*;

// Stubbing
when(repository.findById(id)).thenReturn(Optional.of(entity));
when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

// Verificación
verify(repository).save(any());
verify(repository, times(2)).findById(any());
verify(repository, never()).delete(any());

// Captura de argumentos
ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
verify(repository).save(captor.capture());
User savedUser = captor.getValue();
assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
```

---

## 🥒 Tests BDD con Cucumber

### Estructura de Features

```gherkin
# src/test/resources/features/autenticacion.feature

Feature: Autenticación de Usuarios
  Como usuario del sistema
  Quiero poder autenticarme con mi email y contraseña
  Para acceder a los recursos protegidos

  Background:
    Given existe un usuario con email "admin@local.dev" y password "Admin12345!"

  Scenario: Login exitoso con credenciales válidas
    When el usuario intenta hacer login con email "admin@local.dev" y password "Admin12345!"
    Then el login es exitoso
    And se devuelve un access token
    And se devuelve un refresh token

  Scenario: Login fallido con credenciales inválidas
    When el usuario intenta hacer login con email "admin@local.dev" y password "wrongpass"
    Then el login falla con código 401
    And el mensaje de error es "Invalid credentials"

  Scenario Outline: Validación de formato de email
    When el usuario intenta hacer login con email "<email>" y password "Admin12345!"
    Then el login falla con código <codigo>
    
    Examples:
      | email         | codigo |
      | invalid-email | 400    |
      | @example.com  | 400    |
      | user@         | 400    |
```

### Step Definitions

```java
package com.mx.core.bdd;

import io.cucumber.java.en.*;
import static org.assertj.core.api.Assertions.*;

public class AuthSteps {

    private AuthService authService;
    private AuthTokens result;
    private Exception exception;

    @Given("existe un usuario con email {string} y password {string}")
    public void existeUnUsuario(String email, String password) {
        // Setup de usuario en BD o mock
    }

    @When("el usuario intenta hacer login con email {string} y password {string}")
    public void elUsuarioIntentaHacerLogin(String email, String password) {
        try {
            result = authService.login(email, password);
        } catch (Exception e) {
            exception = e;
        }
    }

    @Then("el login es exitoso")
    public void elLoginEsExitoso() {
        assertThat(result).isNotNull();
        assertThat(exception).isNull();
    }

    @Then("se devuelve un access token")
    public void seDevuelveUnAccessToken() {
        assertThat(result.accessToken()).isNotBlank();
    }
}
```

### Ejecutar Features Específicos

```bash
# Un feature completo
./gradlew test --tests '*CucumberTest' \
  -Dcucumber.filter.tags="@authentication"

# Scenario específico
./gradlew test --tests '*CucumberTest' \
  -Dcucumber.filter.name="Login exitoso"
```

### Ver Reporte Cucumber

```bash
open build/reports/cucumber/cucumber-report.html
```

---

## 🔌 Tests de Integración

### Estructura de un Test de Integración

```java
package com.mx.core.interfaces.rest.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void login_withValidCredentials_returns200() throws Exception {
        String requestBody = """
            {
              "email": "admin@local.dev",
              "password": "Admin12345!"
            }
            """;

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").exists())
            .andExpect(jsonPath("$.refreshToken").exists())
            .andExpect(jsonPath("$.expiresIn").isNumber());
    }

    @Test
    void getUsers_withoutAuthentication_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void getUsers_withValidToken_returns200() throws Exception {
        // Primero hacer login para obtener token
        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@local.dev\",\"password\":\"Admin12345!\"}"))
            .andReturn()
            .getResponse()
            .getContentAsString();

        String token = JsonPath.parse(loginResponse).read("$.accessToken");

        // Usar token en request
        mockMvc.perform(get("/api/v1/users")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray());
    }
}
```

---

## ✍️ Escribir Nuevos Tests

### 1. Test Unitario para un Service

```bash
# Ubicación
src/test/java/com/mx/core/application/service/MiServiceTest.java
```

```java
@ExtendWith(MockitoExtension.class)
class MiServiceTest {

    @Mock
    private MiRepositoryPort repository;
    
    @Mock
    private OtroDependencia dependencia;
    
    private MiService service;

    @BeforeEach
    void setUp() {
        service = new MiService(repository, dependencia);
    }

    @Test
    void metodo_conCasoNormal_retornaResultadoEsperado() {
        // Given
        // ...

        // When
        // ...

        // Then
        // ...
    }

    @Test
    void metodo_conCasoExcepcional_lanzaExcepcion() {
        // Given
        // ...

        // When/Then
        assertThatThrownBy(() -> service.metodo())
            .isInstanceOf(MiException.class);
    }
}
```

### 2. Feature de Cucumber

```bash
# Ubicación
src/test/resources/features/mi-feature.feature
```

```gherkin
Feature: Mi Nueva Funcionalidad
  Como usuario
  Quiero realizar X acción
  Para obtener Y resultado

  Scenario: Caso exitoso
    Given existe un contexto inicial
    When realizo la acción
    Then obtengo el resultado esperado
```

### 3. Step Definitions

```bash
# Ubicación
src/test/java/com/mx/core/bdd/MiSteps.java
```

```java
public class MiSteps {

    @Given("existe un contexto inicial")
    public void existeUnContextoInicial() {
        // Setup
    }

    @When("realizo la acción")
    public void realizoLaAccion() {
        // Ejecutar
    }

    @Then("obtengo el resultado esperado")
    public void obtengoElResultadoEsperado() {
        // Verificar
    }
}
```

---

## ✅ Buenas Prácticas

### Nombres de Tests

```java
// ✅ BIEN: Descriptivo y claro
@Test
void createUser_withDuplicateEmail_throwsUserDuplicateException() { }

// ❌ MAL: No descriptivo
@Test
void test1() { }

// ✅ BIEN: BDD style
@Test
void givenDuplicateEmail_whenCreateUser_thenThrowsException() { }
```

### Organización

```java
class MyServiceTest {

    // ✅ Agrupa tests relacionados
    @Nested
    @DisplayName("Login Tests")
    class LoginTests {
        
        @Test
        void withValidCredentials_returnsTokens() { }
        
        @Test
        void withInvalidEmail_throwsException() { }
        
        @Test
        void withInvalidPassword_throwsException() { }
    }

    @Nested
    @DisplayName("Refresh Token Tests")
    class RefreshTests {
        
        @Test
        void withValidToken_returnsNewTokens() { }
        
        @Test
        void withExpiredToken_throwsException() { }
    }
}
```

### Tests Independientes

```java
// ✅ BIEN: Cada test es independiente
@Test
void test1() {
    User user = createUser("test1@example.com");
    // ... test con user
}

@Test
void test2() {
    User user = createUser("test2@example.com");
    // ... test con user
}

// ❌ MAL: Tests dependen del orden
private static User sharedUser;

@BeforeAll
static void setupAll() {
    sharedUser = createUser("shared@example.com");
}

@Test
void test1() { sharedUser.setStatus("ACTIVE"); }

@Test
void test2() { /* depende del estado de test1 */ }
```

### Mocks Mínimos

```java
// ✅ BIEN: Solo mock lo necesario
@Test
void getUser_withValidId_returnsUser() {
    when(repository.findById(id)).thenReturn(Optional.of(user));
    
    User result = service.getById(id);
    
    assertThat(result).isEqualTo(user);
}

// ❌ MAL: Mock innecesario
@Test
void getUser_withValidId_returnsUser() {
    when(repository.findById(id)).thenReturn(Optional.of(user));
    when(repository.findAll()).thenReturn(List.of());  // No usado
    when(repository.save(any())).thenReturn(user);     // No usado
    
    User result = service.getById(id);
    
    assertThat(result).isEqualTo(user);
}
```

### Aserciones Específicas

```java
// ✅ BIEN: Aserciones específicas
assertThat(result).isNotNull();
assertThat(result.getEmail()).isEqualTo("user@example.com");
assertThat(result.getStatus()).isEqualTo(UserStatus.ACTIVE);

// ❌ MAL: Solo verifica que no sea null
assertThat(result).isNotNull();
```

---

## 📊 Reportes de Tests

### Reporte HTML de JUnit

```bash
./gradlew test
open build/reports/tests/test/index.html
```

### Reporte de Cobertura Jacoco

```bash
./gradlew jacocoTestReport
open build/reports/jacoco/test/html/index.html
```

### Reporte Cucumber

```bash
open build/reports/cucumber/cucumber-report.html
```

### Reporte de Problemas

```bash
open build/reports/problems/problems-report.html
```

---

## 🔄 Integración Continua

### GitHub Actions Example

```yaml
# .github/workflows/test.yml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    services:
      postgres:
        image: postgres:16
        env:
          POSTGRES_DB: core
          POSTGRES_USER: core
          POSTGRES_PASSWORD: core
        ports:
          - 5432:5432
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5

    steps:
      - uses: actions/checkout@v3
      
      - name: Set up Java 21
        uses: actions/setup-java@v3
        with:
          java-version: '21'
          distribution: 'temurin'
      
      - name: Run tests
        run: ./gradlew test jacocoTestReport
      
      - name: Upload coverage
        uses: codecov/codecov-action@v3
        with:
          files: ./build/reports/jacoco/test/jacocoTestReport.xml
```

---

## 🎯 Meta de Cobertura

| Capa | Meta | Actual |
|------|------|--------|
| **Domain** | 100% | ✅ 100% |
| **Application** | 95% | ✅ 95%+ |
| **Infrastructure** | 80% | ✅ 85%+ |
| **Interfaces** | 75% | ✅ 80%+ |
| **GLOBAL** | 90% | ✅ 92%+ |

---

## 📚 Referencias

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)
- [Cucumber Documentation](https://cucumber.io/docs/cucumber/)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)

---

**¿Dudas sobre testing? Revisa la [documentación principal](README.md) o crea un issue.**
