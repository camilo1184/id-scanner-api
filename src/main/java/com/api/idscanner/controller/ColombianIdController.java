package com.api.idscanner.controller;

import com.api.idscanner.dto.BarcodeBase64Request;
import com.api.idscanner.dto.BarcodeUrlRequest;
import com.api.idscanner.dto.ColombianIdResponse;
import com.api.idscanner.service.ColombianIdService;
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

/**
 * Controlador REST para extracción de información de cédulas colombianas.
 */
@RestController
@RequestMapping("/v1/colombian-id")
@RequiredArgsConstructor
@Tag(name = "Colombian ID", description = "API para extracción de información de cédulas colombianas desde código PDF417")
public class ColombianIdController {

    private final ColombianIdService colombianIdService;

    @Operation(
        summary = "Extraer información de cédula desde imagen",
        description = "Sube una imagen del código PDF417 de una cédula colombiana y extrae toda la información personal"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información extraída exitosamente"),
        @ApiResponse(responseCode = "400", description = "Imagen inválida o no es una cédula colombiana"),
        @ApiResponse(responseCode = "415", description = "Tipo de archivo no soportado")
    })
    @PostMapping(value = "/extract/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ColombianIdResponse> extractFromImage(
            @RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            throw new IllegalArgumentException("El archivo no puede estar vacío");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Solo se permiten archivos de imagen");
        }
        
        ColombianIdResponse response = colombianIdService.extractFromImage(file);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Extraer información de cédula desde URL",
        description = "Proporciona la URL de una imagen con el código PDF417 de una cédula colombiana"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información extraída exitosamente"),
        @ApiResponse(responseCode = "400", description = "URL inválida o no es una cédula colombiana")
    })
    @PostMapping("/extract/url")
    public ResponseEntity<ColombianIdResponse> extractFromUrl(
            @Valid @RequestBody BarcodeUrlRequest request) {
        
        ColombianIdResponse response = colombianIdService.extractFromUrl(request.imageUrl());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Extraer información de cédula desde Base64",
        description = "Proporciona una imagen en Base64 del código PDF417 de una cédula colombiana"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información extraída exitosamente"),
        @ApiResponse(responseCode = "400", description = "Base64 inválido o no es una cédula colombiana")
    })
    @PostMapping("/extract/base64")
    public ResponseEntity<ColombianIdResponse> extractFromBase64(
            @Valid @RequestBody BarcodeBase64Request request) {
        
        ColombianIdResponse response = colombianIdService.extractFromBase64(request.base64Image());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Parsear contenido crudo de cédula",
        description = "Recibe el contenido crudo (rawContent) del PDF417 y extrae la información estructurada"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información extraída exitosamente"),
        @ApiResponse(responseCode = "400", description = "Contenido inválido o no corresponde a una cédula colombiana")
    })
    @PostMapping("/parse")
    public ResponseEntity<ColombianIdResponse> parseRawContent(
            @RequestBody RawContentRequest request) {
        
        if (request.rawContent() == null || request.rawContent().isEmpty()) {
            throw new IllegalArgumentException("El contenido no puede estar vacío");
        }
        
        ColombianIdResponse response = colombianIdService.parseRawContent(request.rawContent());
        return ResponseEntity.ok(response);
    }

    /**
     * Request para parsear contenido crudo.
     */
    public record RawContentRequest(String rawContent) {}
}
