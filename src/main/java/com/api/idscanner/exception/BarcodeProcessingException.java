package com.api.idscanner.exception;

/**
 * Excepción para errores en el procesamiento de códigos de barras.
 */
public class BarcodeProcessingException extends RuntimeException {
    
    public BarcodeProcessingException(String message) {
        super(message);
    }
    
    public BarcodeProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
