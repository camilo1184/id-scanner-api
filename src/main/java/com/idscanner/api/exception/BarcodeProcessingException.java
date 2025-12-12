package com.idscanner.api.exception;

/**
 * Exception thrown when barcode processing fails.
 */
public class BarcodeProcessingException extends RuntimeException {
    
    public BarcodeProcessingException(String message) {
        super(message);
    }
    
    public BarcodeProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
