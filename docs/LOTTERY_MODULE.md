# 🎰 Módulo de Lotería - Análisis de Melate, Revancha y Revanchita

## 📋 Descripción

Módulo completo para **scraping, almacenamiento y análisis estadístico** de sorteos históricos de:
- 🎯 **Melate**
- 🔄 **Revancha**
- ⚡ **Revanchita**

Datos obtenidos desde el sitio oficial de **Pronósticos Deportivos** (www.pronosticos.gob.mx).

---

## ✨ Características

### 🔍 Scraping Robusto
- ✅ Web scraping con Jsoup
- ✅ Parsing inteligente de HTML
- ✅ Manejo de errores y timeouts
- ✅ User-agent configurable
- ✅ Retry logic opcional

### 💾 Almacenamiento
- ✅ Persistencia en PostgreSQL
- ✅ Índices optimizados para consultas
- ✅ Constraint único (gameType + drawNumber)
- ✅ Metadata adicional en JSON

### 📊 Análisis Estadístico
- ✅ **Frecuencia de números** con ventanas configurables
- ✅ **Números calientes** (hot numbers)
- ✅ **Números fríos** (cold numbers)
- ✅ **Pares más frecuentes**
- ✅ **Tríos más frecuentes**
- ✅ **Gaps** (sorteos desde última aparición)
- ✅ **Distribución por decenas** (1-10, 11-20, etc.)
- ✅ **Distribución de sumas**
- ✅ **Distribución par/impar**

### ⚡ Performance
- ✅ Caché con Caffeine (60 min TTL)
- ✅ Consultas optimizadas con índices
- ✅ Paginación en consultas grandes
- ✅ @Transactional(readOnly = true)

---

## 🏗️ Arquitectura

Siguiendo la **arquitectura hexagonal** del proyecto:

```
lottery/
├── domain/
│   └── model/
│       ├── LotteryDraw.java          # Entidad de dominio
│       ├── NumberAnalysis.java       # VO para análisis
│       ├── GameType.java             # Enum de juegos
│       └── NumberClassification.java # HOT, COLD, NORMAL
│
├── application/
│   ├── port/
│   │   ├── in/
│   │   │   ├── SyncLotteryDrawsUseCase.java     # UC: Sincronizar
│   │   │   ├── QueryLotteryDrawsUseCase.java    # UC: Consultar
│   │   │   └── AnalyzeLotteryNumbersUseCase.java # UC: Analizar
│   │   └── out/
│   │       ├── LotteryDrawRepositoryPort.java   # Puerto BD
│   │       └── LotteryScraperPort.java          # Puerto Scraper
│   └── service/
│       ├── LotterySyncService.java      # Implementación sync
│       ├── LotteryQueryService.java     # Implementación query
│       └── LotteryAnalysisService.java  # Implementación análisis
│
├── infrastructure/
│   ├── persistence/
│   │   ├── entity/
│   │   │   └── LotteryDrawEntity.java
│   │   ├── repository/
│   │   │   └── JpaLotteryDrawRepository.java
│   │   ├── adapter/
│   │   │   └── LotteryDrawRepositoryAdapter.java
│   │   └── mapper/
│   │       └── LotteryDrawPersistenceMapper.java
│   └── scraper/
│       └── PronosticosScraperAdapter.java
│
└── interfaces/
    └── rest/
        ├── controller/
        │   ├── LotterySyncController.java
        │   ├── LotteryDrawController.java
        │   └── LotteryAnalysisController.java
        ├── dto/
        │   ├── LotteryDrawResponse.java
        │   └── NumberAnalysisResponse.java
        └── mapper/
            └── LotteryRestMapper.java
```

---

## 🚀 Inicio Rápido

### 1. Configurar Base de Datos

La migración `V6__create_lottery_draws_table.sql` se ejecuta automáticamente.

### 2. Sincronizar Sorteos

```bash
# Sincronizar Melate
curl -X POST http://localhost:8080/api/v1/lottery/sync/MELATE \
  -H "Authorization: Bearer <token>"

# Sincronizar Revancha
curl -X POST http://localhost:8080/api/v1/lottery/sync/REVANCHA \
  -H "Authorization: Bearer <token>"

# Sincronizar Revanchita
curl -X POST http://localhost:8080/api/v1/lottery/sync/REVANCHITA \
  -H "Authorization: Bearer <token>"

# Sincronizar todos
curl -X POST http://localhost:8080/api/v1/lottery/sync/all \
  -H "Authorization: Bearer <token>"
```

### 3. Consultar Sorteos

```bash
# Último sorteo de Melate
curl http://localhost:8080/api/v1/lottery/draws/game/MELATE/latest

# Últimos 50 sorteos
curl http://localhost:8080/api/v1/lottery/draws/game/MELATE/recent?limit=50

# Sorteo específico
curl http://localhost:8080/api/v1/lottery/draws/game/MELATE/draw/4567

# Por rango de fechas
curl "http://localhost:8080/api/v1/lottery/draws/game/MELATE/date-range?startDate=2025-01-01&endDate=2026-02-26"
```

### 4. Análisis Estadístico

```bash
# Números calientes (últimos 100 sorteos)
curl "http://localhost:8080/api/v1/lottery/analysis/MELATE/hot-numbers?window=100&limit=10"

# Números fríos
curl "http://localhost:8080/api/v1/lottery/analysis/MELATE/cold-numbers?window=100&limit=10"

# Frecuencia completa
curl "http://localhost:8080/api/v1/lottery/analysis/MELATE/frequency?window=100"

# Pares más frecuentes
curl "http://localhost:8080/api/v1/lottery/analysis/MELATE/pairs?window=200&limit=20"

# Tríos más frecuentes
curl "http://localhost:8080/api/v1/lottery/analysis/MELATE/trios?window=200&limit=20"

# Gaps (sorteos desde última aparición)
curl http://localhost:8080/api/v1/lottery/analysis/MELATE/gaps

# Distribución por decenas
curl "http://localhost:8080/api/v1/lottery/analysis/MELATE/decade-distribution?window=100"

# Distribución de sumas
curl "http://localhost:8080/api/v1/lottery/analysis/MELATE/sum-distribution?window=100"

# Distribución par/impar
curl "http://localhost:8080/api/v1/lottery/analysis/MELATE/even-odd?window=100"
```

---

## 📡 API Endpoints

### Sincronización (Requiere permisos)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/v1/lottery/sync/{gameType}` | Sincronizar juego específico |
| `POST` | `/api/v1/lottery/sync/all` | Sincronizar todos los juegos |

### Consultas (Público)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/v1/lottery/draws/{id}` | Sorteo por ID |
| `GET` | `/api/v1/lottery/draws/game/{gameType}` | Todos los sorteos de un juego |
| `GET` | `/api/v1/lottery/draws/game/{gameType}/paged` | Sorteos paginados |
| `GET` | `/api/v1/lottery/draws/game/{gameType}/recent` | Últimos N sorteos |
| `GET` | `/api/v1/lottery/draws/game/{gameType}/latest` | Último sorteo |
| `GET` | `/api/v1/lottery/draws/game/{gameType}/draw/{n}` | Sorteo por número |
| `GET` | `/api/v1/lottery/draws/game/{gameType}/date-range` | Por rango de fechas |
| `GET` | `/api/v1/lottery/draws/game/{gameType}/draw-range` | Por rango de números |
| `GET` | `/api/v1/lottery/draws/game/{gameType}/count` | Contar sorteos |

### Análisis (Público)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/v1/lottery/analysis/{gameType}/frequency` | Frecuencia de números |
| `GET` | `/api/v1/lottery/analysis/{gameType}/hot-numbers` | Números calientes |
| `GET` | `/api/v1/lottery/analysis/{gameType}/cold-numbers` | Números fríos |
| `GET` | `/api/v1/lottery/analysis/{gameType}/pairs` | Pares más frecuentes |
| `GET` | `/api/v1/lottery/analysis/{gameType}/trios` | Tríos más frecuentes |
| `GET` | `/api/v1/lottery/analysis/{gameType}/gaps` | Gaps por número |
| `GET` | `/api/v1/lottery/analysis/{gameType}/decade-distribution` | Distribución por decenas |
| `GET` | `/api/v1/lottery/analysis/{gameType}/sum-distribution` | Distribución de sumas |
| `GET` | `/api/v1/lottery/analysis/{gameType}/even-odd` | Distribución par/impar |

---

## 📊 Ejemplos de Respuestas

### Sorteo Individual

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "gameType": "MELATE",
  "drawNumber": 4567,
  "drawDate": "2026-02-26",
  "numbers": [5, 12, 23, 34, 45, 56],
  "additionalNumber": 15,
  "sum": 175,
  "evenCount": 3,
  "oddCount": 3
}
```

### Número Caliente

```json
{
  "gameType": "MELATE",
  "number": 23,
  "frequency": 145,
  "percentage": 14.5,
  "classification": "HOT",
  "drawsSinceLastAppearance": 2
}
```

### Par Frecuente

```json
{
  "number1": 12,
  "number2": 23,
  "frequency": 45
}
```

### Distribución Par/Impar

```json
{
  "evenCount": 2897,
  "oddCount": 3103,
  "evenPercentage": 48.28,
  "oddPercentage": 51.72
}
```

---

## ⚙️ Configuración

### Variables de Entorno

```bash
# URL del sitio de Pronósticos
LOTTERY_SCRAPER_URL=https://www.pronosticos.gob.mx

# Timeout para scraping (ms)
LOTTERY_SCRAPER_TIMEOUT=10000

# User-Agent para requests
LOTTERY_USER_AGENT="Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36"

# TTL de caché (minutos)
LOTTERY_CACHE_TTL=60
```

### Permisos Requeridos

| Permiso | Descripción | Roles |
|---------|-------------|-------|
| `lottery.read` | Consultar sorteos | USER, ADMIN |
| `lottery.sync` | Sincronizar datos | ADMIN |
| `lottery.analyze` | Análisis estadístico | USER, ADMIN |

---

## 🔧 Uso Avanzado

### Análisis con Ventanas

El parámetro `window` controla cuántos sorteos usar en el análisis:

```bash
# Últimos 50 sorteos
?window=50

# Últimos 100 sorteos
?window=100

# Últimos 200 sorteos
?window=200

# Todos los sorteos (null o sin parámetro)
```

**Recomendaciones:**
- **Números calientes/fríos:** Window 50-100 sorteos
- **Tendencias recientes:** Window 20-50 sorteos
- **Análisis histórico completo:** Sin window o window muy grande

### Interpretación de Resultados

#### Números Calientes (HOT)
- Frecuencia > 15% por encima del promedio
- **Uso:** Considerar en jugadas futuras
- **Ventana recomendada:** 100 sorteos

#### Números Fríos (COLD)
- Frecuencia > 15% por debajo del promedio
- **Uso:** Evaluar si están "atrasados"
- **Ventana recomendada:** 200+ sorteos

#### Gaps
- **Gap = 0:** Apareció en el último sorteo
- **Gap alto:** Muchos sorteos sin aparecer
- **Uso:** Identificar números "retrasados"

#### Pares y Tríos
- Combinaciones que aparecen juntas frecuentemente
- **Uso:** Estrategias de selección de números
- **Ventana recomendada:** 200+ sorteos

---

## 🧪 Testing

### Unit Tests

```bash
./gradlew test --tests "*LotteryTest"
```

### Integration Tests

```bash
./gradlew test --tests "*LotteryIT"
```

### Test Manual con Swagger

1. Ir a http://localhost:8080/swagger-ui.html
2. Buscar "Lottery" en tags
3. Probar endpoints

---

## 📈 Métricas y Observabilidad

### Logs

Todos los servicios incluyen logging estructurado:

```json
{
  "timestamp": "2026-02-26T10:30:45.123Z",
  "level": "INFO",
  "logger": "c.m.c.application.service.lottery.LotterySyncService",
  "message": "Sync completed for MELATE: 15 new, 0 existing",
  "gameType": "MELATE",
  "newDraws": 15,
  "existingDraws": 0
}
```

### Métricas de Caché

```bash
# Ver estadísticas de caché
curl http://localhost:8080/actuator/metrics/cache.gets
curl http://localhost:8080/actuator/metrics/cache.puts
```

---

## 🔄 Sincronización Programada (Opcional)

Para sincronizar automáticamente, puedes agregar un scheduled job:

```java
@Scheduled(cron = "0 0 2 * * *")  // Diario a las 2am
public void syncDaily() {
    syncLotteryDrawsUseCase.syncAllGames();
}
```

---

## 🐛 Troubleshooting

### Scraping Falla

**Problema:** No se obtienen datos del sitio

**Soluciones:**
1. Verificar conectividad: `curl https://www.pronosticos.gob.mx`
2. Revisar logs para ver errores de parsing
3. Validar selectores CSS en `PronosticosScraperAdapter`
4. Aumentar timeout: `LOTTERY_SCRAPER_TIMEOUT=15000`

### Selectores CSS Desactualizados

El sitio de Pronósticos puede cambiar su estructura HTML.

**Solución:**
1. Inspeccionar el HTML actual del sitio
2. Actualizar selectores en `PronosticosScraperAdapter.parseDraws()`
3. Ejemplos de selectores comunes:
   ```java
   // Opción 1
   Elements draws = doc.select("table.resultados tbody tr");
   
   // Opción 2
   Elements draws = doc.select(".sorteo-item");
   
   // Opción 3
   Elements draws = doc.select("div[data-sorteo]");
   ```

### Sin Datos en Análisis

**Problema:** Los análisis retornan vacíos

**Causa:** No hay sorteos sincronizados

**Solución:**
```bash
# Sincronizar datos primero
curl -X POST http://localhost:8080/api/v1/lottery/sync/all \
  -H "Authorization: Bearer <admin-token>"
```

---

## 🎯 Casos de Uso Recomendados

### 1. Dashboard de Números Calientes

```bash
GET /api/v1/lottery/analysis/MELATE/hot-numbers?window=100&limit=10
GET /api/v1/lottery/analysis/MELATE/cold-numbers?window=100&limit=10
GET /api/v1/lottery/analysis/MELATE/gaps
```

### 2. Generador de Jugadas

```bash
# Obtener números calientes
GET /api/v1/lottery/analysis/MELATE/hot-numbers?window=50&limit=15

# Obtener pares frecuentes
GET /api/v1/lottery/analysis/MELATE/pairs?window=100&limit=10

# Aplicar lógica de selección en frontend
```

### 3. Análisis Histórico

```bash
# Todos los sorteos del 2025
GET /api/v1/lottery/draws/game/MELATE/date-range?startDate=2025-01-01&endDate=2025-12-31

# Análisis de frecuencia sin ventana
GET /api/v1/lottery/analysis/MELATE/frequency

# Distribución completa
GET /api/v1/lottery/analysis/MELATE/decade-distribution
```

### 4. Tendencias Recientes

```bash
# Últimos 20 sorteos
GET /api/v1/lottery/draws/game/MELATE/recent?limit=20

# Números calientes recientes
GET /api/v1/lottery/analysis/MELATE/hot-numbers?window=20&limit=5
```

---

## 📚 Documentación Técnica

### Modelo de Datos

**LotteryDraw:**
- `id`: UUID único
- `gameType`: MELATE | REVANCHA | REVANCHITA
- `drawNumber`: Número secuencial del sorteo
- `drawDate`: Fecha del sorteo
- `numbers`: Lista de 6 números (1-56)
- `additionalNumber`: Número adicional
- `source`: URL de origen
- `metadata`: JSON con info adicional

### Algoritmos de Análisis

**Clasificación de Números:**
```
avgFrequency = 6.0 números por sorteo
threshold = count / totalDraws

HOT: threshold > avgFrequency * 1.15
NORMAL: 0.85 <= threshold <= 1.15
COLD: threshold < avgFrequency * 0.85
```

**Gap (Sorteos desde última aparición):**
```
Para cada número:
  - Buscar en sorteos ordenados (más reciente primero)
  - Contar posición donde aparece
  - Gap = posición (0 = último sorteo)
```

---

## 🚀 Roadmap

### Fase 1 (Actual) ✅
- [x] Scraping básico
- [x] Almacenamiento en BD
- [x] Consultas API
- [x] Análisis estadístico

### Fase 2 (Futuro)
- [ ] Machine Learning para predicciones
- [ ] Análisis de patrones temporales
- [ ] Comparación entre juegos
- [ ] Webhooks para nuevos sorteos
- [ ] Export a Excel/PDF
- [ ] Dashboard visual
- [ ] API de recomendaciones

---

## 📞 Soporte

**Documentación:**
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/v3/api-docs

**Logs:**
```bash
# Ver logs de lotería
grep "lottery" logs/application.log

# Ver errores de scraping
grep "Error scraping" logs/application.log
```

---

**¡Módulo de Lotería listo! 🎰🚀**

