#!/bin/bash

echo "🧪 Validación del Security Pipeline"
echo "===================================="
echo ""

# 1. Iniciar aplicación en background
echo "1️⃣  Iniciando aplicación..."
./gradlew bootRun > /tmp/bootrun.log 2>&1 &
BOOT_PID=$!

# Esperar a que arranque (máximo 30s)
echo "   Esperando que arranque (máximo 30s)..."
for i in {1..30}; do
    if grep -q "Started CoreBackendApplication" /tmp/bootrun.log 2>/dev/null; then
        echo "   ✅ Aplicación iniciada"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "   ❌ Timeout esperando inicio"
        kill $BOOT_PID 2>/dev/null
        exit 1
    fi
    sleep 1
done

echo ""
echo "2️⃣  Testeando endpoints..."
echo ""

# Test 1: Sin autenticación (debe fallar 401)
echo "📍 Test 1: GET /api/v1/users/me sin token"
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/v1/users/me)
if [ "$RESPONSE" = "401" ]; then
    echo "   ✅ 401 Unauthorized (correcto)"
else
    echo "   ❌ Esperado 401, recibido $RESPONSE"
fi

echo ""

# Test 2: Login (obtener token)
echo "📍 Test 2: POST /api/v1/auth/login"
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@local.dev","password":"admin123"}')

ACCESS_TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)

if [ -n "$ACCESS_TOKEN" ]; then
    echo "   ✅ Login exitoso (token obtenido)"
else
    echo "   ❌ Login falló"
    echo "   Response: $LOGIN_RESPONSE"
    kill $BOOT_PID 2>/dev/null
    exit 1
fi

echo ""

# Test 3: Con autenticación (debe funcionar 200)
echo "📍 Test 3: GET /api/v1/users/me con token"
USER_RESPONSE=$(curl -s -w "\nHTTP_CODE:%{http_code}" \
  http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer $ACCESS_TOKEN")

HTTP_CODE=$(echo "$USER_RESPONSE" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
USER_DATA=$(echo "$USER_RESPONSE" | sed 's/HTTP_CODE:.*//')

if [ "$HTTP_CODE" = "200" ]; then
    echo "   ✅ 200 OK (correcto)"
    echo "   Usuario: $(echo $USER_DATA | grep -o '"email":"[^"]*' | cut -d'"' -f4)"
else
    echo "   ❌ Esperado 200, recibido $HTTP_CODE"
fi

echo ""

# Test 4: Observabilidad - Correlation ID
echo "📍 Test 4: Correlation ID propagation"
CORR_RESPONSE=$(curl -s -i \
  -H "X-Correlation-Id: test-123" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  http://localhost:8080/api/v1/users/me 2>&1)

if echo "$CORR_RESPONSE" | grep -q "X-Correlation-Id: test-123"; then
    echo "   ✅ Correlation ID propagado en response"
else
    echo "   ❌ Correlation ID no encontrado en response"
fi

echo ""

# Test 5: Security Headers
echo "📍 Test 5: Security Headers"
HEADERS=$(curl -s -I http://localhost:8080/api/v1/users/me 2>&1)

CHECKS=0
if echo "$HEADERS" | grep -q "Strict-Transport-Security"; then
    echo "   ✅ HSTS presente"
    ((CHECKS++))
fi
if echo "$HEADERS" | grep -q "X-Content-Type-Options"; then
    echo "   ✅ X-Content-Type-Options presente"
    ((CHECKS++))
fi
if echo "$HEADERS" | grep -q "X-Frame-Options"; then
    echo "   ✅ X-Frame-Options presente"
    ((CHECKS++))
fi
if echo "$HEADERS" | grep -q "Content-Security-Policy"; then
    echo "   ✅ Content-Security-Policy presente"
    ((CHECKS++))
fi

if [ $CHECKS -eq 4 ]; then
    echo "   ✅ Todos los security headers presentes"
else
    echo "   ⚠️  Faltan algunos security headers ($CHECKS/4)"
fi

echo ""

# Test 6: Rate Limiting
echo "📍 Test 6: Rate Limiting en /auth/login"
echo "   Enviando 6 requests rápidos..."
RATE_LIMITED=0
for i in {1..6}; do
    STATUS=$(curl -s -o /dev/null -w "%{http_code}" \
      -X POST http://localhost:8080/api/v1/auth/login \
      -H "Content-Type: application/json" \
      -d '{"email":"test","password":"test"}')
    
    if [ "$STATUS" = "429" ]; then
        RATE_LIMITED=1
        break
    fi
done

if [ $RATE_LIMITED -eq 1 ]; then
    echo "   ✅ Rate limit activado (429 Too Many Requests)"
else
    echo "   ⚠️  Rate limit no se activó en 6 requests"
fi

echo ""
echo "===================================="
echo "✅ Validación completada"
echo ""

# Cleanup
echo "🧹 Deteniendo aplicación..."
kill $BOOT_PID 2>/dev/null
sleep 2
lsof -ti:8080 | xargs kill -9 2>/dev/null

echo "✅ Finalizado"
