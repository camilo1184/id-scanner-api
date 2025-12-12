package com.api.idscanner.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Respuesta con el contenido extraído del código de barras.
 */
@Data
public class BarcodeResponse {
    
    private String rawContent;
    private BarcodeType barcodeType;
    private String barcodeFormat;
    private Map<String, Object> parsedContent;
    private LocalDateTime timestamp;
    private BarcodeMetadata metadata;

    /**
     * Metadatos adicionales del código de barras.
     */
    @Data
    public static class BarcodeMetadata {
        private Integer numBits;
        private String orientation;
        private Map<String, Object> resultPoints;
    }
}
