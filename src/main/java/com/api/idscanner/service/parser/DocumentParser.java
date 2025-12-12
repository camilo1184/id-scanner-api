package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;

/**
 * Interface for Colombian document parsers.
 * Each document type has its own parser.
 */
public interface DocumentParser {
    
    /**
     * Checks if this parser can handle the given content.
     * 
     * @param rawContent Raw barcode content
     * @return true if this parser can process the content
     */
    boolean canParse(String rawContent);
    
    /**
     * Parses the content and extracts document information.
     * 
     * @param rawContent Raw barcode content
     * @return Response with extracted information
     */
    ColombianDocumentResponse parse(String rawContent);
    
    /**
     * Gets the document type handled by this parser.
     * 
     * @return Document type
     */
    DocumentType getDocumentType();
    
    /**
     * Gets the parser priority (higher = more priority).
     * Useful when multiple parsers can handle the same content.
     * 
     * @return Parser priority
     */
    default int getPriority() {
        return 0;
    }
}
