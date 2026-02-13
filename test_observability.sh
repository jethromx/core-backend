#!/bin/bash
# Script para verificar endpoints de observabilidad
# Usage: ./test_observability.sh

BASE_URL="${1:-http://localhost:8080}"

echo "🔍 Testing Observability Endpoints on $BASE_URL"
echo ""

# Test 1: Health Check
echo "1️⃣  Health Check"
curl -s "$BASE_URL/actuator/health" | jq . || echo "❌ Failed"
echo ""

# Test 2: Info Endpoint
echo "2️⃣  Info Endpoint"
curl -s "$BASE_URL/actuator/info" | jq . || echo "❌ Failed"
echo ""

# Test 3: Metrics List
echo "3️⃣  Metrics List (first 10)"
curl -s "$BASE_URL/actuator/metrics" | jq '.names[:10]' || echo "❌ Failed"
echo ""

# Test 4: Custom Metrics - Login Failed
echo "4️⃣  Custom Metric: auth.login.failed"
curl -s "$BASE_URL/actuator/metrics/auth.login.failed" | jq . || echo "❌ Failed (might be 0 if no failures yet)"
echo ""

# Test 5: Custom Metrics - Endpoint Latency
echo "5️⃣  Custom Metric: http.endpoint.latency"
curl -s "$BASE_URL/actuator/metrics/http.endpoint.latency" | jq . || echo "❌ Failed"
echo ""

# Test 6: JVM Memory
echo "6️⃣  JVM Memory Usage"
curl -s "$BASE_URL/actuator/metrics/jvm.memory.used" | jq '.measurements[0]' || echo "❌ Failed"
echo ""

# Test 7: HTTP Server Requests
echo "7️⃣  HTTP Server Requests"
curl -s "$BASE_URL/actuator/metrics/http.server.requests" | jq '.measurements[0]' || echo "❌ Failed"
echo ""

# Test 8: Prometheus Format
echo "8️⃣  Prometheus Format (first 20 lines)"
curl -s "$BASE_URL/actuator/prometheus" | head -20 || echo "❌ Failed"
echo ""

# Test 9: Correlation ID Test
echo "9️⃣  Correlation ID Test"
CORRELATION_ID="test-$(date +%s)"
echo "Sending request with X-Correlation-Id: $CORRELATION_ID"
RESPONSE=$(curl -s -H "X-Correlation-Id: $CORRELATION_ID" -I "$BASE_URL/actuator/health")
echo "$RESPONSE" | grep "X-Correlation-Id" || echo "❌ Failed - No correlation ID in response"
echo ""

echo "✅ Observability Tests Complete"
echo ""
echo "💡 Tips:"
echo "   - Generate some login failures: curl -X POST $BASE_URL/api/v1/auth/login -H 'Content-Type: application/json' -d '{\"email\":\"invalid@test.com\",\"password\":\"wrong\"}'"
echo "   - Check metrics again after some activity"
echo "   - Use Grafana/Prometheus for visualization"
