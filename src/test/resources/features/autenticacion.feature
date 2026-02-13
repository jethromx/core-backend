# language: es
Característica: Autenticación de usuarios

  Como usuario del sistema
  Quiero poder autenticarme con mis credenciales
  Para acceder a los recursos protegidos

  Escenario: Login exitoso con credenciales válidas
    Dado que existe un usuario con email "test@example.com" y contraseña "password123"
    Cuando el usuario intenta hacer login con email "test@example.com" y contraseña "password123"
    Entonces el login es exitoso
    Y se devuelven tokens de acceso y refresh

  Escenario: Login fallido con credenciales inválidas
    Dado que existe un usuario con email "test@example.com" y contraseña "password123"
    Cuando el usuario intenta hacer login con email "test@example.com" y contraseña "wrongpassword"
    Entonces el login falla con error "INVALID_CREDENTIALS"

  Escenario: Login fallido con usuario inexistente
    Cuando el usuario intenta hacer login con email "noexiste@example.com" y contraseña "password123"
    Entonces el login falla con error "INVALID_CREDENTIALS"

  Escenario: Login fallido con usuario deshabilitado
    Dado que existe un usuario deshabilitado con email "disabled@example.com" y contraseña "password123"
    Cuando el usuario intenta hacer login con email "disabled@example.com" y contraseña "password123"
    Entonces el login falla con error "USER_DISABLED"
