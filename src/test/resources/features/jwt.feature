# language: es
Característica: Gestión de tokens JWT

  Como sistema de autenticación
  Quiero generar y validar tokens JWT
  Para mantener sesiones seguras

  Escenario: Generación de access token exitosa
    Dado un usuario con ID "123e4567-e89b-12d3-a456-426614174000"
    Cuando se genera un access token para el usuario
    Entonces el token contiene el ID del usuario
    Y el token es del tipo "access"

  Escenario: Generación de refresh token exitosa
    Dado un usuario con ID "123e4567-e89b-12d3-a456-426614174000"
    Y un JTI "jti-12345"
    Cuando se genera un refresh token para el usuario
    Entonces el token contiene el ID del usuario
    Y el token contiene el JTI
    Y el token es del tipo "refresh"

  Escenario: Validación de token inválido
    Dado un token JWT inválido "token.invalido.aqui"
    Cuando se intenta parsear el token
    Entonces se lanza una excepción
