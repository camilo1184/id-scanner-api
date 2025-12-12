package com.idscanner.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for barcode operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BarcodeResponse {
    
    /**
     * Format of the barcode
     */
    private String format;
    
    /**
     * Decoded text content
     */
    private String text;
    
    /**
     * Base64 encoded image (for generation responses)
     */
    private String imageBase64;
    
    /**
     * Success status
     */
    private boolean success;
    
    /**
     * Error message (if any)
     */
    private String error;
}
