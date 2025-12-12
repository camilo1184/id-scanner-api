# ID Scanner API

High-performance RESTful service built with Java 17 and Spring Boot 3.2, specialized in parsing and extracting personal information from Colombian Identity Documents (Cédula, Alien ID, Driver's License) via PDF417 barcodes. It also serves as a general-purpose barcode reader and generator supporting multiple 1D and 2D formats (QR, EAN, Code128, etc.).

## Features

- **Colombian ID Document Parsing**: Extract structured data from PDF417 barcodes on Colombian identity documents
  - Cédula de Ciudadanía (CC) - Citizenship Card
  - Cédula de Extranjería (CE) - Alien ID
  - Licencia de Conducción - Driver's License

- **General Barcode Reading**: Read and decode multiple barcode formats
  - QR Code
  - PDF417
  - EAN-13, EAN-8
  - Code 128
  - And more formats supported by ZXing

- **Barcode Generation**: Create barcode images in various formats
  - Generate QR codes, Code 128, EAN, PDF417, and other formats
  - Customizable dimensions
  - Base64-encoded PNG output

## Technology Stack

- **Java 17**: Modern Java features and performance
- **Spring Boot 3.2**: Production-ready framework
- **ZXing 3.5.3**: Google's barcode processing library
- **Maven**: Dependency management and build tool
- **Lombok**: Reduce boilerplate code

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Building the Project

```bash
mvn clean install
```

### Running the Application

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080/api/v1`

## API Endpoints

### ID Document Scanning

**POST** `/api/v1/id-document/scan`

Scan and parse a Colombian ID document from an image containing a PDF417 barcode.

- **Content-Type**: `multipart/form-data`
- **Parameter**: `file` (image file)

**Response Example:**
```json
{
  "document": {
    "documentType": "CEDULA",
    "documentNumber": "1234567890",
    "firstName": "JUAN",
    "lastName": "PÉREZ GARCÍA",
    "dateOfBirth": "1990-01-15",
    "gender": "M",
    "bloodType": "O+",
    "placeOfBirth": "BOGOTÁ",
    "issueDate": "2020-05-10",
    "expirationDate": null,
    "rawData": "..."
  },
  "success": true
}
```

### Barcode Reading

**POST** `/api/v1/barcode/read`

Read and decode a barcode from an uploaded image.

- **Content-Type**: `multipart/form-data`
- **Parameter**: `file` (image file)

**Response Example:**
```json
{
  "format": "QR_CODE",
  "text": "https://example.com",
  "success": true
}
```

### Barcode Generation

**POST** `/api/v1/barcode/generate`

Generate a barcode image in the specified format.

- **Content-Type**: `application/json`

**Request Example:**
```json
{
  "content": "https://example.com",
  "format": "QR_CODE",
  "width": 300,
  "height": 300
}
```

**Response Example:**
```json
{
  "format": "QR_CODE",
  "text": "https://example.com",
  "imageBase64": "iVBORw0KGgoAAAANSUhEUg...",
  "success": true
}
```

**Supported Formats:**
- `QR_CODE`
- `PDF_417`
- `CODE_128`
- `EAN_13`
- `EAN_8`
- And more...

### Health Check

**GET** `/api/v1/barcode/health`
**GET** `/api/v1/id-document/health`

Check if the services are running.

## Configuration

Configuration can be customized in `src/main/resources/application.yml`:

```yaml
server:
  port: 8080
  servlet:
    context-path: /api/v1

spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

idscanner:
  barcode:
    max-width: 2000
    max-height: 2000
```

## Error Handling

The API provides structured error responses:

```json
{
  "success": false,
  "error": "Error message description"
}
```

Common HTTP status codes:
- `200 OK`: Successful operation
- `400 Bad Request`: Invalid input or processing error
- `413 Payload Too Large`: File size exceeds limit
- `500 Internal Server Error`: Unexpected error

## Development

### Project Structure

```
src/main/java/com/idscanner/api/
├── controller/          # REST API controllers
├── service/            # Business logic services
├── model/              # Domain models
├── dto/                # Data Transfer Objects
├── exception/          # Custom exceptions and handlers
└── config/             # Configuration classes
```

### Testing

```bash
mvn test
```

## License

This project is open source and available under the MIT License.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.
