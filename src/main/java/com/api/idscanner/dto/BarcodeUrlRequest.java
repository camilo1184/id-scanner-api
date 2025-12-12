package com.api.idscanner.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request para leer un código de barras desde una URL.
 */
public record BarcodeUrlRequest(
    @NotBlank(message = "La URL de la imagen es requerida")
    String imageUrl
) {}
