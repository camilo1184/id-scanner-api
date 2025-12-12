package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BarcodeResponse Tests")
class BarcodeResponseTest {

    @Test
    @DisplayName("Should create response with all fields using setters")
    void testAllFieldsWithSetters() {
        BarcodeResponse response = new BarcodeResponse();
        response.setRawContent("TEST123");
        response.setBarcodeType(BarcodeType.CODE_128);
        response.setBarcodeFormat("CODE_128");
        response.setTimestamp(LocalDateTime.now());
        
        Map<String, Object> parsedContent = new HashMap<>();
        parsedContent.put("key", "value");
        response.setParsedContent(parsedContent);
        
        BarcodeResponse.BarcodeMetadata metadata = new BarcodeResponse.BarcodeMetadata();
        metadata.setNumBits(100);
        metadata.setOrientation("UP");
        response.setMetadata(metadata);
        
        assertNotNull(response);
        assertEquals("TEST123", response.getRawContent());
        assertEquals(BarcodeType.CODE_128, response.getBarcodeType());
        assertEquals("CODE_128", response.getBarcodeFormat());
        assertNotNull(response.getTimestamp());
        assertNotNull(response.getParsedContent());
        assertEquals("value", response.getParsedContent().get("key"));
        assertNotNull(response.getMetadata());
        assertEquals(100, response.getMetadata().getNumBits());
    }

    @Test
    @DisplayName("Should create response with minimal fields")
    void testMinimalFields() {
        BarcodeResponse response = new BarcodeResponse();
        response.setRawContent("ABC");
        
        assertNotNull(response);
        assertEquals("ABC", response.getRawContent());
        assertNull(response.getParsedContent());
        assertNull(response.getMetadata());
    }

    @Test
    @DisplayName("Should handle metadata correctly")
    void testMetadata() {
        BarcodeResponse.BarcodeMetadata metadata = new BarcodeResponse.BarcodeMetadata();
        metadata.setNumBits(256);
        metadata.setOrientation("RIGHT");
        
        Map<String, Object> resultPoints = new HashMap<>();
        resultPoints.put("x", 10);
        resultPoints.put("y", 20);
        metadata.setResultPoints(resultPoints);
        
        assertEquals(256, metadata.getNumBits());
        assertEquals("RIGHT", metadata.getOrientation());
        assertNotNull(metadata.getResultPoints());
        assertEquals(10, metadata.getResultPoints().get("x"));
    }

    @Test
    @DisplayName("Should test equals and hashCode for BarcodeResponse")
    void testEqualsAndHashCode() {
        LocalDateTime now = LocalDateTime.now();
        
        BarcodeResponse response1 = new BarcodeResponse();
        response1.setRawContent("TEST123");
        response1.setBarcodeType(BarcodeType.CODE_128);
        response1.setBarcodeFormat("CODE_128");
        response1.setTimestamp(now);
        
        BarcodeResponse response2 = new BarcodeResponse();
        response2.setRawContent("TEST123");
        response2.setBarcodeType(BarcodeType.CODE_128);
        response2.setBarcodeFormat("CODE_128");
        response2.setTimestamp(now);
        
        BarcodeResponse response3 = new BarcodeResponse();
        response3.setRawContent("DIFFERENT");
        response3.setBarcodeType(BarcodeType.AZTEC);
        
        assertEquals(response1, response2);
        assertEquals(response1.hashCode(), response2.hashCode());
        assertNotEquals(response1, response3);
        assertNotEquals(response1.hashCode(), response3.hashCode());
        assertNotNull(response1);
        assertEquals(response1, response1);
    }

    @Test
    @DisplayName("Should test toString for BarcodeResponse")
    void testToString() {
        BarcodeResponse response = new BarcodeResponse();
        response.setRawContent("TEST123");
        response.setBarcodeType(BarcodeType.CODE_128);
        response.setBarcodeFormat("CODE_128");
        
        String toString = response.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("TEST123"));
        assertTrue(toString.contains("CODE_128"));
    }

    @Test
    @DisplayName("Should test equals and hashCode for BarcodeMetadata")
    void testMetadataEqualsAndHashCode() {
        BarcodeResponse.BarcodeMetadata metadata1 = new BarcodeResponse.BarcodeMetadata();
        metadata1.setNumBits(100);
        metadata1.setOrientation("UP");
        
        BarcodeResponse.BarcodeMetadata metadata2 = new BarcodeResponse.BarcodeMetadata();
        metadata2.setNumBits(100);
        metadata2.setOrientation("UP");
        
        BarcodeResponse.BarcodeMetadata metadata3 = new BarcodeResponse.BarcodeMetadata();
        metadata3.setNumBits(200);
        metadata3.setOrientation("DOWN");
        
        assertEquals(metadata1, metadata2);
        assertEquals(metadata1.hashCode(), metadata2.hashCode());
        assertNotEquals(metadata1, metadata3);
        assertNotNull(metadata1);
        assertEquals(metadata1, metadata1);
    }

    @Test
    @DisplayName("Should test toString for BarcodeMetadata")
    void testMetadataToString() {
        BarcodeResponse.BarcodeMetadata metadata = new BarcodeResponse.BarcodeMetadata();
        metadata.setNumBits(256);
        metadata.setOrientation("RIGHT");
        
        String toString = metadata.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("256"));
        assertTrue(toString.contains("RIGHT"));
    }

    @Test
    @DisplayName("Should test canEqual for BarcodeResponse")
    void testCanEqual() {
        BarcodeResponse response1 = new BarcodeResponse();
        BarcodeResponse response2 = new BarcodeResponse();
        
        assertTrue(response1.canEqual(response2));
        assertTrue(response2.canEqual(response1));
        assertFalse(response1.canEqual(new Object()));
    }

    @Test
    @DisplayName("Should test canEqual for BarcodeMetadata")
    void testMetadataCanEqual() {
        BarcodeResponse.BarcodeMetadata metadata1 = new BarcodeResponse.BarcodeMetadata();
        BarcodeResponse.BarcodeMetadata metadata2 = new BarcodeResponse.BarcodeMetadata();
        
        assertTrue(metadata1.canEqual(metadata2));
        assertTrue(metadata2.canEqual(metadata1));
        assertFalse(metadata1.canEqual(new Object()));
    }

    @Test
    @DisplayName("Should handle null values in equals")
    void testEqualsWithNullValues() {
        BarcodeResponse response1 = new BarcodeResponse();
        response1.setRawContent("TEST");
        
        BarcodeResponse response2 = new BarcodeResponse();
        response2.setRawContent("TEST");
        
        assertEquals(response1, response2);
        
        response1.setMetadata(null);
        response2.setMetadata(null);
        assertEquals(response1, response2);
    }

    @Test
    @DisplayName("Should test all getters with non-null values")
    void testAllGetters() {
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> parsed = new HashMap<>();
        parsed.put("test", "value");
        
        BarcodeResponse.BarcodeMetadata metadata = new BarcodeResponse.BarcodeMetadata();
        metadata.setNumBits(512);
        
        BarcodeResponse response = new BarcodeResponse();
        response.setRawContent("CONTENT");
        response.setBarcodeType(BarcodeType.AZTEC);
        response.setBarcodeFormat("AZTEC");
        response.setParsedContent(parsed);
        response.setTimestamp(now);
        response.setMetadata(metadata);
        
        assertEquals("CONTENT", response.getRawContent());
        assertEquals(BarcodeType.AZTEC, response.getBarcodeType());
        assertEquals("AZTEC", response.getBarcodeFormat());
        assertEquals(parsed, response.getParsedContent());
        assertEquals(now, response.getTimestamp());
        assertEquals(metadata, response.getMetadata());
        assertEquals(512, response.getMetadata().getNumBits());
    }

    @Test
    @DisplayName("Should test metadata with all fields")
    void testMetadataAllFields() {
        Map<String, Object> points = new HashMap<>();
        points.put("p1", 100);
        points.put("p2", 200);
        
        BarcodeResponse.BarcodeMetadata metadata = new BarcodeResponse.BarcodeMetadata();
        metadata.setNumBits(1024);
        metadata.setOrientation("LEFT");
        metadata.setResultPoints(points);
        
        assertEquals(1024, metadata.getNumBits());
        assertEquals("LEFT", metadata.getOrientation());
        assertEquals(points, metadata.getResultPoints());
        assertEquals(100, metadata.getResultPoints().get("p1"));
        assertEquals(200, metadata.getResultPoints().get("p2"));
    }
}
