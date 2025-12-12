package com.idscanner.api.exception;

/**
 * Exception thrown when ID document parsing fails.
 */
public class IdDocumentParseException extends RuntimeException {
    
    public IdDocumentParseException(String message) {
        super(message);
    }
    
    public IdDocumentParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
