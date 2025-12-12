package com.idscanner.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for barcode generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BarcodeGenerateRequest {
    
    /**
     * Content to encode in the barcode
     */
    private String content;
    
    /**
     * Format of barcode to generate (QR_CODE, CODE_128, EAN_13, etc.)
     */
    private String format;
    
    /**
     * Width of the barcode image in pixels (default: 300)
     */
    private Integer width;
    
    /**
     * Height of the barcode image in pixels (default: 300)
     */
    private Integer height;
}
