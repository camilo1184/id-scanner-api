package com.api.idscanner.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request para leer un código de barras desde Base64.
 */
public record BarcodeBase64Request(
    @NotBlank(message = "La imagen en Base64 es requerida")
    String base64Image
) {}
