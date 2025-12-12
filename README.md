# ID Scanner API

API REST para lectura y procesamiento de documentos de identidad y códigos de barras desarrollada con Spring Boot 3.2.

## 🚀 Características

- **Lectura de documentos de identidad** (Cédula de Ciudadanía, Cédula de Extranjería)
- **Lectura de códigos de barras** desde:
  - Archivo de imagen (multipart)
  - URL de imagen
  - Imagen en Base64

- **Generación de códigos de barras** en múltiples formatos

- **Formatos soportados**:
  - **1D**: EAN-13, EAN-8, UPC-A, UPC-E, Code 39, Code 93, Code 128, Codabar, ITF
  - **2D**: PDF417, Data Matrix, Aztec Code
  - **Feed**: GS1 DataBar (RSS-14, RSS Expanded)

## 📋 Requisitos

- Java 17+
- Maven 3.8+

## 🛠️ Instalación

```bash
# Clonar el repositorio
cd BarcodeReaderAPI

# Compilar el proyecto
mvn clean install

# Ejecutar la aplicación
mvn spring-boot:run
```

## 🌐 Endpoints

### Base URL
```
http://localhost:8082/api
```

### Lectura de Códigos de Barras

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/v1/barcode/read/image` | Leer desde imagen (multipart) |
| POST | `/v1/barcode/read/url` | Leer desde URL |
| POST | `/v1/barcode/read/base64` | Leer desde Base64 |

### Generación de Códigos de Barras

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/v1/barcode/generate` | Generar código de barras (JSON con Base64) |
| GET | `/v1/barcode/generate/image` | Generar código de barras (imagen PNG) |
| GET | `/v1/barcode/types` | Listar tipos soportados |

## 📖 Ejemplos de Uso

### Leer código de barras desde URL
```bash
curl -X POST http://localhost:8082/api/v1/barcode/read/url \
  -H "Content-Type: application/json" \
  -d '{"imageUrl": "https://example.com/barcode.png"}'
```

### Generar código de barras EAN-13
```bash
curl -X POST http://localhost:8082/api/v1/barcode/generate \
  -H "Content-Type: application/json" \
  -d '{
    "content": "5901234123457",
    "barcodeType": "EAN_13",
    "width": 300,
    "height": 100
  }'
```

### Generar imagen de código de barras directamente
```bash
curl "http://localhost:8082/api/v1/barcode/generate/image?content=ABC123&type=CODE_128" \
  --output barcode.png
```

## 📚 Documentación

- **Swagger UI**: http://localhost:8082/api/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8082/api/api-docs

## 🏥 Health Check

```bash
curl http://localhost:8082/api/actuator/health
```

## 📊 Tipos de Códigos de Barras

### Códigos 1D (Lineales)

| Tipo | Descripción | Uso común |
|------|-------------|-----------|
| EAN_13 | 13 dígitos | Productos europeos |
| EAN_8 | 8 dígitos | Productos pequeños |
| UPC_A | 12 dígitos | Productos USA/Canadá |
| UPC_E | 8 dígitos | Productos compactos |
| CODE_128 | Alfanumérico | Logística, envíos |
| CODE_39 | Alfanumérico | Industrial, defensa |
| CODE_93 | Alfanumérico | Logística |
| ITF | Numérico par | Cajas de envío |
| CODABAR | Numérico + símbolos | Bibliotecas, salud |

### Códigos 2D

| Tipo | Descripción | Uso común |
|------|-------------|-----------|
| PDF_417 | Alta capacidad | Documentos ID, licencias |
| DATA_MATRIX | Compacto | Electrónica, salud |
| AZTEC | Sin zona quieta | Billetes transporte |

## 🔧 Configuración

El archivo `application.properties` contiene las siguientes configuraciones:

```properties
server.port=8082
server.servlet.context-path=/api
spring.servlet.multipart.max-file-size=10MB
```

## 📦 Dependencias Principales

- Spring Boot 3.2.0
- ZXing 3.5.2 (lectura/generación de códigos de barras)
- SpringDoc OpenAPI 2.3.0 (documentación)

## 📄 Licencia

Apache 2.0
