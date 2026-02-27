# 🚀 Guía Rápida - Módulo de Lotería

## ⏱️ Inicio en 5 Minutos

### 1. Ejecutar la Aplicación

```bash
cd /Users/mb74263/Documents/proyectos-personales/core-backend
./gradlew bootRun
```

Espera a ver: `Started CoreBackendApplication`

### 2. Login como Admin

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@local.dev",
    "password": "Admin12345!"
  }'
```

Copia el `accessToken` de la respuesta.

### 3. Sincronizar Sorteos

```bash
curl -X POST http://localhost:8080/api/v1/lottery/sync/all \
  -H "Authorization: Bearer <TU_TOKEN_AQUI>"
```

Esto descarga y almacena todos los sorteos históricos.

### 4. Probar Análisis

```bash
# Último sorteo
curl http://localhost:8080/api/v1/lottery/draws/game/MELATE/latest

# Números calientes
curl "http://localhost:8080/api/v1/lottery/analysis/MELATE/hot-numbers?window=100&limit=10"

# Gaps
curl http://localhost:8080/api/v1/lottery/analysis/MELATE/gaps
```

### 5. Usar Bruno (Recomendado)

1. Abrir Bruno
2. Open Collection → Seleccionar carpeta `bruno/`
3. Ir a "02 - Auth" → "Login Admin"
4. Ir a "08 - Lottery" → Probar endpoints

---

## 📋 Endpoints Principales

### Sincronización (ADMIN)
```bash
POST /api/v1/lottery/sync/all
POST /api/v1/lottery/sync/MELATE
POST /api/v1/lottery/sync/REVANCHA
POST /api/v1/lottery/sync/REVANCHITA
```

### Consultas (Público)
```bash
GET /api/v1/lottery/draws/game/MELATE/latest
GET /api/v1/lottery/draws/game/MELATE/recent?limit=50
GET /api/v1/lottery/draws/game/MELATE/draw/4567
```

### Análisis (Público)
```bash
GET /api/v1/lottery/analysis/MELATE/hot-numbers?window=100&limit=10
GET /api/v1/lottery/analysis/MELATE/cold-numbers?window=100&limit=10
GET /api/v1/lottery/analysis/MELATE/pairs?window=200&limit=20
GET /api/v1/lottery/analysis/MELATE/trios?window=200&limit=20
GET /api/v1/lottery/analysis/MELATE/gaps
GET /api/v1/lottery/analysis/MELATE/decade-distribution?window=100
GET /api/v1/lottery/analysis/MELATE/sum-distribution?window=100
GET /api/v1/lottery/analysis/MELATE/even-odd?window=100
```

---

## 🎨 Juegos Disponibles

Reemplaza `MELATE` en los endpoints con:
- `MELATE` - Sorteo principal
- `REVANCHA` - Revancha
- `REVANCHITA` - Revanchita

---

## 📊 Swagger UI

Documentación interactiva completa:

```
http://localhost:8080/swagger-ui.html
```

Busca los tags:
- **Lottery Sync** - Sincronización
- **Lottery Draws** - Consultas
- **Lottery Analysis** - Análisis

---

## ⚠️ Nota Importante sobre Scraping

El scraper en `PronosticosScraperAdapter.java` usa selectores CSS genéricos.

**DEBES AJUSTAR** los selectores según la estructura real del sitio:

1. Visita https://www.pronosticos.gob.mx/resultados/melate
2. Inspecciona el HTML (F12)
3. Identifica los selectores correctos
4. Actualiza en `PronosticosScraperAdapter.parseDraws()`:

```java
Elements drawElements = doc.select("TU_SELECTOR_AQUI");
```

Selectores comunes:
- `table.resultados tbody tr`
- `.resultado-sorteo`
- `div.sorteo`
- `[data-sorteo]`

---

## 🔧 Si el Scraping Falla

1. **Ver logs:**
   ```bash
   tail -f logs/application.log | grep lottery
   ```

2. **Probar selector manualmente:**
   - Usar herramientas como SelectorGadget
   - Probar en consola del navegador

3. **Plan B - API alternativa:**
   Si el sitio bloquea scraping, considera usar una API oficial si existe.

---

## ✅ Checklist

- [ ] Aplicación corriendo (./gradlew bootRun)
- [ ] Login exitoso (obtener token)
- [ ] Sincronización ejecutada (POST /sync/all)
- [ ] Sorteos almacenados (GET /latest funciona)
- [ ] Análisis disponible (GET /hot-numbers retorna datos)
- [ ] Swagger UI accesible
- [ ] Bruno collection funciona

---

## 📚 Documentación Completa

- **Módulo:** `docs/LOTTERY_MODULE.md`
- **Implementación:** `LOTTERY_IMPLEMENTATION_SUMMARY.md`
- **API:** http://localhost:8080/swagger-ui.html

---

**¡Listo para analizar sorteos de Melate, Revancha y Revanchita! 🎰🚀**

