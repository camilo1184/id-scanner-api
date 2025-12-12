package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BarcodeGenerateRequest Tests")
class BarcodeGenerateRequestTest {

    @Test
    @DisplayName("Should create request with all fields using setters")
    void testAllFieldsWithSetters() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setContent("TEST123");
        request.setWidth(400);
        request.setHeight(150);
        request.setMargin(10);
        
        assertNotNull(request);
        assertEquals(BarcodeType.CODE_128, request.getBarcodeType());
        assertEquals("TEST123", request.getContent());
        assertEquals(400, request.getWidth());
        assertEquals(150, request.getHeight());
        assertEquals(10, request.getMargin());
    }

    @Test
    @DisplayName("Should have default values")
    void testDefaultValues() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        
        assertEquals(BarcodeType.CODE_128, request.getBarcodeType());
        assertEquals(300, request.getWidth());
        assertEquals(100, request.getHeight());
        assertEquals(2, request.getMargin());
    }

    @Test
    @DisplayName("Should support EAN_13 type")
    void testEAN13Type() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.EAN_13);
        request.setContent("5901234123457");
        request.setWidth(300);
        request.setHeight(100);
        request.setMargin(5);
        
        assertEquals(BarcodeType.EAN_13, request.getBarcodeType());
        assertEquals("5901234123457", request.getContent());
        assertEquals(300, request.getWidth());
        assertEquals(100, request.getHeight());
        assertEquals(5, request.getMargin());
    }

    @Test
    @DisplayName("Should support DATA_MATRIX type")
    void testDataMatrixType() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.DATA_MATRIX);
        request.setContent("DATA");
        
        assertNotNull(request);
        assertEquals(BarcodeType.DATA_MATRIX, request.getBarcodeType());
        assertEquals("DATA", request.getContent());
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        request1.setBarcodeType(BarcodeType.CODE_128);
        request1.setContent("TEST");
        request1.setWidth(300);
        request1.setHeight(100);
        request1.setMargin(2);
        
        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        request2.setBarcodeType(BarcodeType.CODE_128);
        request2.setContent("TEST");
        request2.setWidth(300);
        request2.setHeight(100);
        request2.setMargin(2);
        
        BarcodeGenerateRequest request3 = new BarcodeGenerateRequest();
        request3.setBarcodeType(BarcodeType.EAN_13);
        request3.setContent("DIFFERENT");
        
        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
        assertNotEquals(request1, request3);
        assertNotEquals(request1.hashCode(), request3.hashCode());
        assertNotNull(request1);
        assertEquals(request1, request1);
    }

    @Test
    @DisplayName("Should test toString")
    void testToString() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setContent("TEST123");
        request.setWidth(400);
        request.setHeight(150);
        
        String toString = request.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("TEST123"));
        assertTrue(toString.contains("CODE_128"));
        assertTrue(toString.contains("400"));
        assertTrue(toString.contains("150"));
    }

    @Test
    @DisplayName("Should test canEqual")
    void testCanEqual() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        
        assertTrue(request1.canEqual(request2));
        assertTrue(request2.canEqual(request1));
        assertFalse(request1.canEqual(new Object()));
    }

    @Test
    @DisplayName("Should support all barcode types")
    void testAllBarcodeTypes() {
        BarcodeType[] types = {
            BarcodeType.EAN_13, BarcodeType.EAN_8, BarcodeType.UPC_A, 
            BarcodeType.UPC_E, BarcodeType.CODE_39, BarcodeType.CODE_93,
            BarcodeType.CODE_128, BarcodeType.CODABAR, BarcodeType.ITF,
            BarcodeType.RSS_14, BarcodeType.RSS_EXPANDED, BarcodeType.DATA_MATRIX,
            BarcodeType.AZTEC, BarcodeType.PDF_417, BarcodeType.MAXICODE
        };
        
        for (BarcodeType type : types) {
            BarcodeGenerateRequest request = new BarcodeGenerateRequest();
            request.setBarcodeType(type);
            request.setContent("TEST");
            
            assertEquals(type, request.getBarcodeType());
            assertEquals("TEST", request.getContent());
        }
    }

    @Test
    @DisplayName("Should handle null content")
    void testNullContent() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(null);
        
        assertNull(request.getContent());
    }

    @Test
    @DisplayName("Should handle different dimensions")
    void testDifferentDimensions() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setWidth(500);
        request.setHeight(200);
        request.setMargin(15);
        
        assertEquals(500, request.getWidth());
        assertEquals(200, request.getHeight());
        assertEquals(15, request.getMargin());
    }

    @Test
    @DisplayName("Should test with minimal margin")
    void testMinimalMargin() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setMargin(0);
        
        assertEquals(0, request.getMargin());
    }

    @Test
    @DisplayName("Should test with large dimensions")
    void testLargeDimensions() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setWidth(1000);
        request.setHeight(500);
        request.setMargin(50);
        
        assertEquals(1000, request.getWidth());
        assertEquals(500, request.getHeight());
        assertEquals(50, request.getMargin());
    }

    @Test
    @DisplayName("Should detect differences when barcodeType is null")
    void testEqualsBarcodeTypeNull() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        request1.setBarcodeType(null);
        request1.setContent("TEST");
        
        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        request2.setBarcodeType(BarcodeType.CODE_128);
        request2.setContent("TEST");
        
        assertNotEquals(request1, request2);
        assertNotEquals(request2, request1);
    }

    @Test
    @DisplayName("Should detect differences when content is null")
    void testEqualsContentNull() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        request1.setContent(null);
        
        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        request2.setContent("TEST");
        
        assertNotEquals(request1, request2);
    }

    @Test
    @DisplayName("Should detect differences when width is different")
    void testEqualsWidthDifferent() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        request1.setWidth(300);
        
        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        request2.setWidth(400);
        
        assertNotEquals(request1, request2);
    }

    @Test
    @DisplayName("Should detect differences when height is different")
    void testEqualsHeightDifferent() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        request1.setHeight(100);
        
        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        request2.setHeight(200);
        
        assertNotEquals(request1, request2);
    }

    @Test
    @DisplayName("Should detect differences when margin is different")
    void testEqualsMarginDifferent() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        request1.setMargin(2);
        
        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        request2.setMargin(5);
        
        assertNotEquals(request1, request2);
    }

    @Test
    @DisplayName("Should handle multiple null fields")
    void testMultipleNullFields() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        request1.setBarcodeType(null);
        request1.setContent(null);
        
        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        request2.setBarcodeType(null);
        request2.setContent(null);
        
        assertEquals(request1, request2);
    }

    @Test
    @DisplayName("Should test equals with same values")
    void testEqualsSameValues() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        request1.setBarcodeType(BarcodeType.AZTEC);
        request1.setContent("DATA");
        request1.setWidth(250);
        request1.setHeight(250);
        request1.setMargin(10);
        
        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        request2.setBarcodeType(BarcodeType.AZTEC);
        request2.setContent("DATA");
        request2.setWidth(250);
        request2.setHeight(250);
        request2.setMargin(10);
        
        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
    }

    @Test
    @DisplayName("Should test with PDF_417 type")
    void testPDF417Type() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.PDF_417);
        request.setContent("https://example.com");
        request.setWidth(300);
        request.setHeight(300);
        
        assertEquals(BarcodeType.PDF_417, request.getBarcodeType());
        assertEquals("https://example.com", request.getContent());
    }
}
