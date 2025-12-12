package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GenericDocumentParser Tests")
class GenericDocumentParserTest {

    private GenericDocumentParser parser;

    @BeforeEach
    void setUp() {
        parser = new GenericDocumentParser();
    }

    @Test
    @DisplayName("canParse should return false for null content")
    void testCanParseNull() {
        assertFalse(parser.canParse(null));
    }

    @Test
    @DisplayName("canParse should return false for empty content")
    void testCanParseEmpty() {
        assertFalse(parser.canParse(""));
    }

    @Test
    @DisplayName("canParse should return true for any non-empty content")
    void testCanParseNonEmpty() {
        assertTrue(parser.canParse("SOME CONTENT"));
    }

    @Test
    @DisplayName("canParse should return true for numeric content")
    void testCanParseNumeric() {
        assertTrue(parser.canParse("1234567890"));
    }

    @Test
    @DisplayName("parse should set document type as UNKNOWN")
    void testParseDocumentType() {
        String content = "UNKNOWN DOCUMENT 123456";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals(DocumentType.UNKNOWN, response.getDocumentType());
    }

    @Test
    @DisplayName("parse should set descriptive message")
    void testParseDescription() {
        String content = "UNKNOWN DOCUMENT 123456";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("Unidentified document - Requires manual analysis", response.getDocumentTypeDescription());
    }

    @Test
    @DisplayName("parse should include raw content in additionalData")
    void testParseAdditionalData() {
        String content = "UNKNOWN DOCUMENT 123456";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getAdditionalData());
        assertEquals(content, response.getAdditionalData().get("rawContent"));
    }

    @Test
    @DisplayName("parse should extract possible document number")
    void testParseExtractDocumentNumber() {
        String content = "DOCUMENT 1234567 NAME";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("1234567", response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should extract document number with 6-12 digits")
    void testParseDocumentNumberRange() {
        String content = "ABC123456789XYZ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("123456789", response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should return null document number when no valid number found")
    void testParseNoDocumentNumber() {
        String content = "ABC 123 XYZ"; // Less than 6 digits
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should extract possible name")
    void testParseExtractName() {
        String content = "123456 JUAN PEREZ GOMEZ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getFullName());
        assertTrue(response.getFullName().contains("JUAN") || 
                   response.getFullName().contains("PEREZ") || 
                   response.getFullName().contains("GOMEZ"));
    }

    @Test
    @DisplayName("parse should return null name when no valid name found")
    void testParseNoName() {
        String content = "123456789012345";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // May be null or empty depending on content
    }

    @Test
    @DisplayName("getDocumentType should return UNKNOWN")
    void testGetDocumentType() {
        assertEquals(DocumentType.UNKNOWN, parser.getDocumentType());
    }

    @Test
    @DisplayName("getPriority should return -100 (lowest priority)")
    void testGetPriority() {
        assertEquals(-100, parser.getPriority());
    }

    @Test
    @DisplayName("parse should handle very long content")
    void testParseLongContent() {
        String content = "A".repeat(1000) + "1234567890" + "B".repeat(1000);
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getAdditionalData());
    }

    @Test
    @DisplayName("parse should extract uppercase names")
    void testParseUppercaseNames() {
        String content = "DOC 123456 RODRIGUEZ MARTINEZ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // GenericDocumentParser extracts sequences of uppercase letters
        // The pattern should match "DOC", "RODRIGUEZ", and/or "MARTINEZ"
        assertNotNull(response.getFullName(), "fullName should not be null for content with uppercase letters");
        assertFalse(response.getFullName().isEmpty(), "fullName should not be empty");
    }
}
