package com.idscanner.api.dto;

import com.idscanner.api.model.ColombianIdDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for Colombian ID document scanning.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdDocumentResponse {
    
    /**
     * Parsed document data
     */
    private ColombianIdDocument document;
    
    /**
     * Success status
     */
    private boolean success;
    
    /**
     * Error message (if any)
     */
    private String error;
}
