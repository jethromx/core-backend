#!/bin/bash

echo "✅ Security Pipeline Validation"
echo "================================"
echo ""

# Test 1: Login
echo "1️⃣  Login con credenciales válidas"
TOKEN_JSON=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@demo.com","password":"demo"}')

TOKEN=$(echo "$TOKEN_JSON" | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)

if [ -n "$TOKEN" ]; then
    echo "   ✅ Login exitoso - Token obtenido"
else
    echo "   ❌ Login falló"
    echo "   Response: $TOKEN_JSON"
    exit 1
fi

echo ""

# Test 2: GET /users/me CON token (@PreAuthorize validado)
echo "2️⃣  GET /api/v1/users/me CON token"
USER_DATA=$(curl -s http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer $TOKEN")

EMAIL=$(echo "$USER_DATA" | grep -o '"email":"[^"]*' | cut -d'"' -f4)

if [ -n "$EMAIL" ]; then
    echo "   ✅ 200 OK - @PreAuthorize('isAuthenticated()') funciona"
    echo "   Usuario: $EMAIL"
else
    echo "   ❌ Falló"
    echo "   Response: $USER_DATA"
fi

echo ""

# Test 3: GET /users/me SIN token (debe bloquear)
echo "3️⃣  GET /api/v1/users/me SIN token"
NO_TOKEN_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/v1/users/me)

if [ "$NO_TOKEN_CODE" = "403" ]; then
    echo "   ✅ 403 Forbidden - Correctamente bloqueado"
elif [ "$NO_TOKEN_CODE" = "401" ]; then
    echo "   ✅ 401 Unauthorized - Correctamente bloqueado"
else
    echo "   ❌ Esperado 401/403, recibido $NO_TOKEN_CODE"
fi

echo ""
echo "================================"
echo "✅ Validación completada"
