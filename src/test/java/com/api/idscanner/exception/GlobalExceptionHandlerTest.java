package com.api.idscanner.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("handleBarcodeProcessingException should return BAD_REQUEST with error details")
    void testHandleBarcodeProcessingException() {
        BarcodeProcessingException exception = new BarcodeProcessingException("Error processing barcode");

        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleBarcodeProcessingException(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.BAD_REQUEST.value(), body.get("status"));
        assertEquals("Error de procesamiento", body.get("error"));
        assertEquals("Error processing barcode", body.get("message"));
        assertNotNull(body.get("timestamp"));
    }

    @Test
    @DisplayName("handleValidationExceptions should return BAD_REQUEST with field errors")
    void testHandleValidationExceptions() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        
        FieldError fieldError1 = new FieldError("request", "content", "must not be blank");
        FieldError fieldError2 = new FieldError("request", "width", "must be positive");
        
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(List.of(fieldError1, fieldError2));

        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleValidationExceptions(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.BAD_REQUEST.value(), body.get("status"));
        assertEquals("Error de validación", body.get("error"));
        assertNotNull(body.get("details"));
        
        @SuppressWarnings("unchecked")
        Map<String, String> details = (Map<String, String>) body.get("details");
        assertEquals(2, details.size());
        assertTrue(details.containsKey("content"));
        assertTrue(details.containsKey("width"));
    }

    @Test
    @DisplayName("handleMaxSizeException should return PAYLOAD_TOO_LARGE")
    void testHandleMaxSizeException() {
        MaxUploadSizeExceededException exception = new MaxUploadSizeExceededException(10_000_000L);

        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleMaxSizeException(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, response.getStatusCode());
        
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE.value(), body.get("status"));
        assertEquals("Archivo muy grande", body.get("error"));
        assertNotNull(body.get("message"));
    }

    @Test
    @DisplayName("handleIllegalArgumentException should return BAD_REQUEST")
    void testHandleIllegalArgumentException() {
        IllegalArgumentException exception = new IllegalArgumentException("Invalid parameter");

        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleIllegalArgumentException(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.BAD_REQUEST.value(), body.get("status"));
        assertEquals("Argumento inválido", body.get("error"));
        assertEquals("Invalid parameter", body.get("message"));
    }

    @Test
    @DisplayName("handleGenericException should return INTERNAL_SERVER_ERROR")
    void testHandleGenericException() {
        Exception exception = new RuntimeException("Unexpected error");

        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleGenericException(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), body.get("status"));
        assertEquals("Error interno del servidor", body.get("error"));
        assertEquals("Ha ocurrido un error inesperado", body.get("message"));
    }
}
