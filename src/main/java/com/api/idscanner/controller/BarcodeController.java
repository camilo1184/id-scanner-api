package com.api.idscanner.controller;

import com.api.idscanner.dto.*;
import com.api.idscanner.service.BarcodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Controlador REST para operaciones con códigos de barras.
 */
@RestController
@RequestMapping("/v1/barcode")
@RequiredArgsConstructor
@Tag(name = "Barcode", description = "API para lectura y generación de códigos de barras")
public class BarcodeController {

    private final BarcodeService barcodeService;

    @Operation(
        summary = "Leer código de barras desde archivo de imagen",
        description = "Sube una imagen con un código de barras y extrae su contenido. " +
                     "Soporta formatos: EAN-13, EAN-8, UPC-A, UPC-E, Code 39, Code 93, Code 128, ITF, Codabar, PDF417, Data Matrix, Aztec"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Código de barras decodificado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Imagen inválida o código de barras no encontrado"),
        @ApiResponse(responseCode = "415", description = "Tipo de archivo no soportado")
    })
    @PostMapping(value = "/read/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BarcodeResponse> readBarcodeFromImage(
            @RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            throw new IllegalArgumentException("El archivo no puede estar vacío");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Solo se permiten archivos de imagen");
        }
        
        BarcodeResponse response = barcodeService.readBarcodeFromImage(file);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Leer código de barras desde URL",
        description = "Proporciona la URL de una imagen con código de barras para extraer su contenido"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Código de barras decodificado exitosamente"),
        @ApiResponse(responseCode = "400", description = "URL inválida o código de barras no encontrado")
    })
    @PostMapping("/read/url")
    public ResponseEntity<BarcodeResponse> readBarcodeFromUrl(
            @Valid @RequestBody BarcodeUrlRequest request) {
        
        BarcodeResponse response = barcodeService.readBarcodeFromUrl(request.imageUrl());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Leer código de barras desde Base64",
        description = "Proporciona una imagen en formato Base64 con código de barras para extraer su contenido"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Código de barras decodificado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Base64 inválido o código de barras no encontrado")
    })
    @PostMapping("/read/base64")
    public ResponseEntity<BarcodeResponse> readBarcodeFromBase64(
            @Valid @RequestBody BarcodeBase64Request request) {
        
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(request.base64Image());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Generar código de barras",
        description = "Genera un código de barras con el contenido y formato especificado. " +
                     "Tipos soportados: EAN_13, EAN_8, UPC_A, UPC_E, CODE_39, CODE_93, CODE_128, CODABAR, ITF, PDF_417, DATA_MATRIX, AZTEC"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Código de barras generado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos")
    })
    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateBarcode(
            @Valid @RequestBody BarcodeGenerateRequest request) {
        
        String barcodeBase64 = barcodeService.generateBarcode(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "barcode", "data:image/png;base64," + barcodeBase64,
            "format", "PNG",
            "barcodeType", request.getBarcodeType().toString(),
            "dimensions", request.getWidth() + "x" + request.getHeight()
        ));
    }

    @Operation(
        summary = "Generar código de barras (imagen directa)",
        description = "Genera un código de barras y lo devuelve como imagen PNG"
    )
    @GetMapping(value = "/generate/image", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> generateBarcodeImage(
            @RequestParam String content,
            @RequestParam(defaultValue = "CODE_128") BarcodeType type,
            @RequestParam(defaultValue = "300") Integer width,
            @RequestParam(defaultValue = "100") Integer height) {
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(type);
        request.setWidth(width);
        request.setHeight(height);
        
        String base64 = barcodeService.generateBarcode(request);
        byte[] imageBytes = java.util.Base64.getDecoder().decode(base64);
        
        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(imageBytes);
    }

    @Operation(
        summary = "Obtener tipos de códigos de barras soportados",
        description = "Devuelve la lista de todos los tipos de códigos de barras soportados por el API"
    )
    @GetMapping("/types")
    public ResponseEntity<Map<String, Object>> getSupportedTypes() {
        return ResponseEntity.ok(Map.of(
            "1D_barcodes", Map.of(
                "EAN_13", "European Article Number - 13 dígitos (productos europeos)",
                "EAN_8", "European Article Number - 8 dígitos (productos pequeños)",
                "UPC_A", "Universal Product Code - 12 dígitos (USA/Canadá)",
                "UPC_E", "Universal Product Code - 8 dígitos (comprimido)",
                "CODE_39", "Code 39 - Alfanumérico (uso industrial)",
                "CODE_93", "Code 93 - Alfanumérico compacto",
                "CODE_128", "Code 128 - Alta densidad (logística)",
                "CODABAR", "Codabar - Bibliotecas, bancos de sangre",
                "ITF", "Interleaved 2 of 5 - Cajas de envío"
            ),
            "2D_barcodes", Map.of(
                "PDF_417", "PDF417 - Documentos de identidad",
                "DATA_MATRIX", "Data Matrix - Componentes electrónicos",
                "AZTEC", "Aztec Code - Billetes de transporte"
            ),
            "feed_barcodes", Map.of(
                "RSS_14", "GS1 DataBar - Retail",
                "RSS_EXPANDED", "GS1 DataBar Expanded - Con datos adicionales"
            )
        ));
    }
}
