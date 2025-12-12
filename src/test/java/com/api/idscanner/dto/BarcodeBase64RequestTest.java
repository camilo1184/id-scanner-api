package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BarcodeBase64Request Tests")
class BarcodeBase64RequestTest {

    @Test
    @DisplayName("Should create request with base64 image")
    void testCreateWithBase64() {
        String base64 = "iVBORw0KGgoAAAANSUhEUgAAAAUA";
        BarcodeBase64Request request = new BarcodeBase64Request(base64);
        
        assertNotNull(request);
        assertEquals(base64, request.base64Image());
    }

    @Test
    @DisplayName("Should support null base64")
    void testNullBase64() {
        BarcodeBase64Request request = new BarcodeBase64Request(null);
        
        assertNotNull(request);
        assertNull(request.base64Image());
    }

    @Test
    @DisplayName("Should support empty base64")
    void testEmptyBase64() {
        BarcodeBase64Request request = new BarcodeBase64Request("");
        
        assertNotNull(request);
        assertEquals("", request.base64Image());
    }

    @Test
    @DisplayName("Should handle data URI format")
    void testDataUriFormat() {
        String dataUri = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAUA";
        BarcodeBase64Request request = new BarcodeBase64Request(dataUri);
        
        assertEquals(dataUri, request.base64Image());
    }

    @Test
    @DisplayName("Should be immutable record")
    void testImmutability() {
        BarcodeBase64Request request1 = new BarcodeBase64Request("ABC123");
        BarcodeBase64Request request2 = new BarcodeBase64Request("ABC123");
        
        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
    }

    @Test
    @DisplayName("Should have proper toString")
    void testToString() {
        BarcodeBase64Request request = new BarcodeBase64Request("TEST_BASE64");
        String str = request.toString();
        
        assertNotNull(str);
        assertTrue(str.contains("TEST_BASE64"));
    }
}
