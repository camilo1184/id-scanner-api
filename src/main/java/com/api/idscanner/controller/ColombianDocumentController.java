package com.api.idscanner.controller;

import com.api.idscanner.dto.BarcodeBase64Request;
import com.api.idscanner.dto.BarcodeUrlRequest;
import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import com.api.idscanner.service.ColombianDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Map;


/**
 * Controlador REST para extracción de información de documentos colombianos.
 * Soporta múltiples tipos: Cédula de Ciudadanía, Cédula de Extranjería,
 * Licencia de Conducción, Tarjeta de Identidad, etc.
 */
@RestController
@RequestMapping("/v1/colombian-document")
@RequiredArgsConstructor
@Tag(name = "Colombian Documents", description = "API para extracción de información de documentos colombianos desde códigos PDF417")
public class ColombianDocumentController {

    private final ColombianDocumentService colombianDocumentService;

    @Operation(
        summary = "Extraer información de documento desde imagen",
        description = "Sube una imagen del código PDF417 de un documento colombiano y extrae toda la información. " +
                     "Detecta automáticamente el tipo de documento: Cédula de Ciudadanía, Cédula de Extranjería, " +
                     "Licencia de Conducción, Tarjeta de Identidad, etc."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información extraída exitosamente"),
        @ApiResponse(responseCode = "400", description = "Imagen inválida o documento no reconocido"),
        @ApiResponse(responseCode = "415", description = "Tipo de archivo no soportado")
    })
    @PostMapping(value = "/extract/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ColombianDocumentResponse> extractFromImage(
            @RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            throw new IllegalArgumentException("El archivo no puede estar vacío");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Solo se permiten archivos de imagen");
        }
        
        ColombianDocumentResponse response = colombianDocumentService.extractFromImage(file);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Extraer información de documento desde URL",
        description = "Proporciona la URL de una imagen con el código PDF417 de un documento colombiano"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información extraída exitosamente"),
        @ApiResponse(responseCode = "400", description = "URL inválida o documento no reconocido")
    })
    @PostMapping("/extract/url")
    public ResponseEntity<ColombianDocumentResponse> extractFromUrl(
            @Valid @RequestBody BarcodeUrlRequest request) {
        
        ColombianDocumentResponse response = colombianDocumentService.extractFromUrl(request.imageUrl());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Extraer información de documento desde Base64",
        description = "Proporciona una imagen en Base64 del código PDF417 de un documento colombiano"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información extraída exitosamente"),
        @ApiResponse(responseCode = "400", description = "Base64 inválido o documento no reconocido")
    })
    @PostMapping("/extract/base64")
    public ResponseEntity<ColombianDocumentResponse> extractFromBase64(
            @Valid @RequestBody BarcodeBase64Request request) {
        
        ColombianDocumentResponse response = colombianDocumentService.extractFromBase64(request.base64Image());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Parsear contenido crudo de documento",
        description = "Recibe el contenido crudo (rawContent) del PDF417 y extrae la información estructurada. " +
                     "Detecta automáticamente el tipo de documento."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información extraída exitosamente"),
        @ApiResponse(responseCode = "400", description = "Contenido inválido o documento no reconocido")
    })
    @PostMapping("/parse")
    public ResponseEntity<ColombianDocumentResponse> parseRawContent(
            @RequestBody RawContentRequest request) {
        
        if (request.rawContent() == null || request.rawContent().isEmpty()) {
            throw new IllegalArgumentException("El contenido no puede estar vacío");
        }
        
        ColombianDocumentResponse response = colombianDocumentService.parseRawContent(request.rawContent());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Obtener tipos de documentos soportados",
        description = "Devuelve la lista de todos los tipos de documentos colombianos soportados por el API"
    )
    @GetMapping("/types")
    public ResponseEntity<Map<String, Object>> getSupportedDocumentTypes() {
        List<Map<String, String>> types = Arrays.stream(DocumentType.values())
            .filter(t -> t != DocumentType.UNKNOWN)
            .map(t -> Map.of(
                "code", t.getCode(),
                "name", t.name(),
                "description", t.getDescription()
            ))
            .toList();
        
        return ResponseEntity.ok(Map.of(
            "supportedDocuments", types,
            "totalSupported", types.size(),
            "barcodeFormat", "PDF417",
            "note", "El sistema detecta automáticamente el tipo de documento basándose en el contenido del código de barras"
        ));
    }

    /**
     * Request para parsear contenido crudo.
     */
    public record RawContentRequest(String rawContent) {}
}
