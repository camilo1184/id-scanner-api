package com.idscanner.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a generic barcode that has been read.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BarcodeData {
    
    /**
     * Format of the barcode (e.g., QR_CODE, PDF_417, EAN_13, etc.)
     */
    private String format;
    
    /**
     * The decoded text content
     */
    private String text;
    
    /**
     * Raw byte data (if applicable)
     */
    private byte[] rawBytes;
}
