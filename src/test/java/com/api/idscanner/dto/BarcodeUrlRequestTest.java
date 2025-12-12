package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BarcodeUrlRequest Tests")
class BarcodeUrlRequestTest {

    @Test
    @DisplayName("Should create request with URL")
    void testCreateWithUrl() {
        BarcodeUrlRequest request = new BarcodeUrlRequest("https://example.com/barcode.png");
        
        assertNotNull(request);
        assertEquals("https://example.com/barcode.png", request.imageUrl());
    }

    @Test
    @DisplayName("Should support null URL")
    void testNullUrl() {
        BarcodeUrlRequest request = new BarcodeUrlRequest(null);
        
        assertNotNull(request);
        assertNull(request.imageUrl());
    }

    @Test
    @DisplayName("Should support empty URL")
    void testEmptyUrl() {
        BarcodeUrlRequest request = new BarcodeUrlRequest("");
        
        assertNotNull(request);
        assertEquals("", request.imageUrl());
    }

    @Test
    @DisplayName("Should be immutable record")
    void testImmutability() {
        BarcodeUrlRequest request1 = new BarcodeUrlRequest("https://test.com");
        BarcodeUrlRequest request2 = new BarcodeUrlRequest("https://test.com");
        
        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
    }

    @Test
    @DisplayName("Should have proper toString")
    void testToString() {
        BarcodeUrlRequest request = new BarcodeUrlRequest("https://test.com");
        String str = request.toString();
        
        assertNotNull(str);
        assertTrue(str.contains("https://test.com"));
    }
}
