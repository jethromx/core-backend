# Documentación de Data Export (CSV, Excel, PDF)

## Descripción

Sistema de exportación de datos en múltiples formatos (CSV, Excel, PDF) implementado con arquitectura hexagonal. Permite exportar cualquier conjunto de datos tabulares con headers personalizados.

## Arquitectura

### Componentes Principales

```
src/main/java/com/mx/core/
├── domain/model/
│   └── ExportFormat.java                    # Enum de formatos
├── application/
│   ├── port/
│   │   ├── in/
│   │   │   └── ExportDataUseCase.java       # Puerto de entrada
│   │   └── out/
│   │       └── DataExportPort.java          # Puerto de salida
│   └── service/
│       └── DataExportService.java           # Servicio coordinador
└── infrastructure/adapter/export/
    ├── CsvExportAdapter.java                # Implementación CSV
    ├── ExcelExportAdapter.java              # Implementación Excel
    └── PdfExportAdapter.java                # Implementación PDF
```

### Diagrama de Flujo

```
Cliente HTTP
    ↓
ExportController
    ↓
ExportDataUseCase (DataExportService)
    ↓
DataExportPort (Selecciona adaptador según formato)
    ↓
[CsvExportAdapter | ExcelExportAdapter | PdfExportAdapter]
    ↓
ByteArrayOutputStream (Archivo descargable)
```

## Dependencias

```gradle
// Data Export (CSV, Excel, PDF)
implementation 'com.opencsv:opencsv:5.9'
implementation 'org.apache.poi:poi:5.2.5'
implementation 'org.apache.poi:poi-ooxml:5.2.5'
implementation 'com.itextpdf:itext7-core:8.0.3'
```

| Librería | Versión | Propósito |
|----------|---------|-----------|
| OpenCSV | 5.9 | Generación de archivos CSV |
| Apache POI | 5.2.5 | Generación de archivos Excel (.xlsx) |
| Apache POI OOXML | 5.2.5 | Soporte para formato Office Open XML |
| iText7 | 8.0.3 | Generación de archivos PDF |

## Formatos Soportados

### 1. CSV (Comma-Separated Values)

```java
ExportFormat.CSV
```

**Características:**
- Content-Type: `text/csv`
- Extensión: `.csv`
- Encoding: UTF-8
- Separador: `,` (coma)
- Delimitador de texto: `"` (comillas dobles)

**Casos de uso:**
- Importación a Excel/Google Sheets
- Procesamiento con scripts
- Almacenamiento eficiente de grandes volúmenes

**Ejemplo de salida:**
```csv
ID,Email,First Name,Last Name,Active,Created At
123e4567-e89b-12d3-a456-426614174000,john@example.com,John,Doe,Yes,2024-01-15T10:30:00Z
```

### 2. Excel (XLSX)

```java
ExportFormat.EXCEL
```

**Características:**
- Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- Extensión: `.xlsx`
- Formato: Office Open XML
- Headers con estilo: Fondo azul oscuro, texto blanco, centrado
- Auto-ajuste de columnas
- Soporte para tipos de datos (números, booleanos, texto)

**Casos de uso:**
- Reportes ejecutivos
- Análisis de datos en Excel
- Presentaciones profesionales
- Compartir con usuarios no técnicos

**Características del archivo generado:**
- Hoja de cálculo: "Data"
- Headers en la fila 1 con formato destacado
- Ajuste automático de anchos de columna
- Preserva tipos de datos nativos

### 3. PDF (Portable Document Format)

```java
ExportFormat.PDF
```

**Características:**
- Content-Type: `application/pdf`
- Extensión: `.pdf`
- Librería: iText7
- Headers con fondo gris y texto en negrita
- Tabla con ancho completo de página

**Casos de uso:**
- Documentos oficiales
- Reportes imprimibles
- Archivos de auditoría
- Distribución de informes estáticos

**Características del PDF generado:**
- Tabla con columnas proporcionalesHeaders destacados con fondo gris
- Texto centrado en headers
- Formato de tabla limpio y profesional

## API REST

### 1. Exportar Usuarios

```http
GET /api/v1/export/users?format={format}
```

**Parámetros:**
- `format` (opcional): CSV | EXCEL | PDF (default: CSV)

**Autenticación:** Requiere permisos `user:read`

**Ejemplo:**
```bash
curl -X GET \
  -H "Authorization: Bearer {token}" \
  "http://localhost:8080/api/v1/export/users?format=EXCEL" \
  --output users_20240615_143025.xlsx
```

**Respuesta exitosa:**
- Status: 200 OK
- Headers:
  - `Content-Type`: Depende del formato
  - `Content-Disposition`: attachment; filename="users_20240615_143025.{ext}"
  - `Content-Length`: Tamaño del archivo
- Body: Archivo binario

**Respuesta sin datos:**
- Status: 204 NO_CONTENT
- Body: "No hay datos para exportar"

**Respuesta de error:**
- Status: 500 INTERNAL_SERVER_ERROR
- Body: "Error al generar la exportación"

### 2. Exportar Datos Personalizados

```http
POST /api/v1/export/custom?format={format}
```

**Parámetros:**
- `format` (opcional): CSV | EXCEL | PDF (default: CSV)

**Autenticación:** Requiere permisos `export:custom`

**Body (JSON):**
```json
{
  "fileName": "mi_reporte",
  "headers": ["Columna1", "Columna2", "Columna3"],
  "data": [
    {
      "Columna1": "Valor1",
      "Columna2": "Valor2",
      "Columna3": "Valor3"
    },
    {
      "Columna1": "ValorA",
      "Columna2": "ValorB",
      "Columna3": "ValorC"
    }
  ]
}
```

**Ejemplo:**
```bash
curl -X POST \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "fileName": "sales_report",
    "headers": ["Product", "Quantity", "Price", "Total"],
    "data": [
      {"Product": "Laptop", "Quantity": 5, "Price": 1200, "Total": 6000},
      {"Product": "Mouse", "Quantity": 20, "Price": 25, "Total": 500}
    ]
  }' \
  "http://localhost:8080/api/v1/export/custom?format=PDF" \
  --output sales_report_20240615_143025.pdf
```

## Uso Programático

### 1. Inyectar el Use Case

```java
@RestController
@RequiredArgsConstructor
public class ReportController {
    
    private final ExportDataUseCase exportDataUseCase;
    
    @GetMapping("/reports/sales")
    public ResponseEntity<byte[]> exportSales(@RequestParam ExportFormat format) {
        // Obtener datos
        List<Sale> sales = saleService.findAll();
        
        // Preparar headers
        List<String> headers = Arrays.asList("ID", "Product", "Amount", "Date");
        
        // Preparar datos
        List<Map<String, Object>> data = sales.stream()
            .map(sale -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("ID", sale.getId());
                row.put("Product", sale.getProduct());
                row.put("Amount", sale.getAmount());
                row.put("Date", sale.getDate().toString());
                return row;
            })
            .collect(Collectors.toList());
        
        // Exportar
        String fileName = "sales_" + LocalDateTime.now() + 
            exportDataUseCase.getFileExtension(format);
        ByteArrayOutputStream outputStream = 
            exportDataUseCase.exportData(data, headers, format, fileName);
        
        // Respuesta
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.setContentType(
            MediaType.parseMediaType(exportDataUseCase.getContentType(format))
        );
        responseHeaders.setContentDispositionFormData("attachment", fileName);
        
        return ResponseEntity.ok()
            .headers(responseHeaders)
            .body(outputStream.toByteArray());
    }
}
```

### 2. Usar Adaptador Directamente

```java
@Service
@RequiredArgsConstructor
public class CustomExportService {
    
    private final CsvExportAdapter csvExportAdapter;
    
    public byte[] exportToCsv(List<User> users) {
        List<String> headers = Arrays.asList("ID", "Email", "Name");
        
        List<Map<String, Object>> data = users.stream()
            .map(user -> Map.of(
                "ID", user.getId(),
                "Email", user.getEmail(),
                "Name", user.getFirstName() + " " + user.getLastName()
            ))
            .collect(Collectors.toList());
        
        ByteArrayOutputStream baos = csvExportAdapter.export(
            data, headers, ExportFormat.CSV
        );
        
        return baos.toByteArray();
    }
}
```

## Crear Nuevo Adaptador de Exportación

### 1. Implementar DataExportPort

```java
@Component
@Slf4j
public class JsonExportAdapter implements DataExportPort {
    
    @Override
    public ByteArrayOutputStream export(
            List<Map<String, Object>> data, 
            List<String> headers, 
            ExportFormat format) {
        
        log.debug("Exporting {} rows to JSON", data.size());
        
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.writeValue(baos, data);
            return baos;
        } catch (Exception e) {
            log.error("Error exporting to JSON", e);
            throw new RuntimeException("Failed to export to JSON", e);
        }
    }
    
    @Override
    public boolean supports(ExportFormat format) {
        return format == ExportFormat.JSON; // Agregar a enum
    }
}
```

### 2. Agregar al ExportFormat Enum

```java
public enum ExportFormat {
    CSV,
    EXCEL,
    PDF,
    JSON  // Nuevo formato
}
```

### 3. Actualizar DataExportService

```java
public String getContentType(ExportFormat format) {
    return switch (format) {
        case CSV -> "text/csv";
        case EXCEL -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        case PDF -> "application/pdf";
        case JSON -> "application/json";  // Nuevo
    };
}

public String getFileExtension(ExportFormat format) {
    return switch (format) {
        case CSV -> ".csv";
        case EXCEL -> ".xlsx";
        case PDF -> ".pdf";
        case JSON -> ".json";  // Nuevo
    };
}
```

## Nombres de Archivos

Los archivos exportados siguen el patrón:
```
{nombre_base}_{timestamp}.{ext}
```

**Ejemplos:**
- `users_20240615_143025.csv`
- `sales_report_20240615_143025.xlsx`
- `audit_20240615_143025.pdf`

**Timestamp:** `yyyyMMdd_HHmmss` (año-mes-día_hora-minuto-segundo)

## Limitaciones y Consideraciones

### Tamaño de Datos

- **CSV**: ✅ Soporta millones de filas (memoria eficiente)
- **Excel**: ⚠️ Recomendado hasta 100,000 filas (limitación de Apache POI)
- **PDF**: ⚠️ Recomendado hasta 10,000 filas (puede generar archivos grandes)

### Memoria

Todos los formatos generan el archivo en memoria (`ByteArrayOutputStream`). Para datasets muy grandes, considerar:
- Escribir directamente a disco
- Usar streaming
- Implementar paginación de exportación

### Paginación en Exportación

El endpoint `/export/users` usa paginación con tamaño máximo de 200. Para exportar más usuarios:

**Opción 1: Aumentar límite de PageRequest**
```java
public record PageRequest(int page, int size) {
    public PageRequest {
        if (size > 10000) throw new IllegalArgumentException("size max 10000");
    }
}
```

**Opción 2: Exportación por lotes**
```java
List<User> allUsers = new ArrayList<>();
int page = 0;
PageResult<User> result;
do {
    result = userService.search("", new PageRequest(page++, 200));
    allUsers.addAll(result.items());
} while (result.items().size() == 200);
```

## Testing

### Test con curl

```bash
# Exportar usuarios en CSV
curl -X GET \
  -H "Authorization: Bearer ${TOKEN}" \
  "http://localhost:8080/api/v1/export/users?format=CSV" \
  --output users.csv

# Exportar usuarios en Excel
curl -X GET \
  -H "Authorization: Bearer ${TOKEN}" \
  "http://localhost:8080/api/v1/export/users?format=EXCEL" \
  --output users.xlsx

# Exportar usuarios en PDF
curl -X GET \
  -H "Authorization: Bearer ${TOKEN}" \
  "http://localhost:8080/api/v1/export/users?format=PDF" \
  --output users.pdf

# Exportación personalizada
curl -X POST \
  -H "Authorization: Bearer ${TOKEN}" \
  -H "Content-Type: application/json" \
  -d '{
    "fileName": "custom_data",
    "headers": ["Col1", "Col2"],
    "data": [
      {"Col1": "A", "Col2": "B"},
      {"Col1": "C", "Col2": "D"}
    ]
  }' \
  "http://localhost:8080/api/v1/export/custom?format=CSV" \
  --output custom_data.csv
```

### Test con Bruno

Crear archivo `export_users.bru`:

```
meta {
  name: Export Users
  type: http
  seq: 1
}

get {
  url: {{base_url}}/api/v1/export/users?format=EXCEL
  body: none
  auth: bearer
}

auth:bearer {
  token: {{auth_token}}
}

params:query {
  format: EXCEL
}
```

## Internacionalización

El sistema de export está integrado con i18n:

```java
@RestController
@RequiredArgsConstructor
public class ExportController {
    
    private final I18nService i18nService;
    
    @GetMapping("/export/users")
    public ResponseEntity<?> exportUsers(@RequestParam ExportFormat format) {
        if (users.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(i18nService.getMessage("export.no.data"));
        }
        // ...
    }
}
```

**Mensajes disponibles:**
- `export.generating` - "Generando exportación..." / "Generating export..."
- `export.success` - "Exportación generada exitosamente" / "Export generated successfully"
- `export.failed` - "Error al generar la exportación" / "Failed to generate export"
- `export.no.data` - "No hay datos para exportar" / "No data to export"
- `export.no.headers` - "Los headers son requeridos" / "Headers are required"

## Seguridad

### Permisos Requeridos

```java
@PreAuthorize("hasAuthority('user:read')")
public ResponseEntity<?> exportUsers() { }

@PreAuthorize("hasAuthority('export:custom')")
public ResponseEntity<?> exportCustomData() { }
```

### Validaciones

- ✅ Validación de datos no vacíos
- ✅ Validación de headers no vacíos (custom export)
- ✅ Validación de formato válido
- ✅ Autenticación y autorización mediante JWT
- ✅ Logs de auditoría para exportaciones

## Mejores Prácticas

1. ✅ **Nombrar archivos descriptivamente**: Incluir timestamp para evitar sobrescrituras
2. ✅ **Validar datos antes de exportar**: Verificar que hay datos disponibles
3. ✅ **Usar tipos de datos apropiados**: Excel soporta números y booleanos nativos
4. ✅ **Limitar tamaño de exportación**: Implementar paginación o advertencias
5. ✅ **Internacionalizar mensajes**: Usar i18n para respuestas de error
6. ✅ **Logs apropiados**: Registrar exportaciones para auditoría
7. ✅ **Headers HTTP correctos**: Content-Type y Content-Disposition apropiados

## Troubleshooting

### Problema: Archivo Excel corrupto

**Causa**: Falta cerrar Workbook o flush ByteArrayOutputStream

**Solución**:
```java
try (Workbook workbook = new XSSFWorkbook();
     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
    // ... código ...
    workbook.write(baos);  // ¡Importante!
    return baos;
}
```

### Problema: PDF con caracteres especiales incorrectos

**Causa**: Encoding incorrecto o falta soporte para caracteres no ASCII

**Solución**: Usar UTF-8 y verificar que iText soporte el charset

### Problema: CSV abre mal en Excel

**Causa**: Excel espera BOM (Byte Order Mark) para UTF-8

**Solución**:
```java
baos.write(0xEF);
baos.write(0xBB);
baos.write(0xBF);  // UTF-8 BOM
```

### Problema: OutOfMemoryError con exportaciones grandes

**Causa**: Dataset muy grande, todo en memoria

**Solución**:
- Implementar exportación por streaming
- Usar archivos temporales en lugar de ByteArrayOutputStream
- Limitar tamaño máximo de exportación
- Aumentar memoria JVM: `-Xmx2G`

## Referencias

- [OpenCSV Documentation](http://opencsv.sourceforge.net/)
- [Apache POI](https://poi.apache.org/)
- [iText7 Documentation](https://itextpdf.com/en/resources/api-documentation)
- [Spring Content Negotiation](https://docs.spring.io/spring-framework/docs/current/reference/html/web.html#mvc-config-content-negotiation)
