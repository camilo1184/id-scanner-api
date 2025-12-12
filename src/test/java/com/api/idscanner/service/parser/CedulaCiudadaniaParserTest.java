package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CedulaCiudadaniaParser Tests")
class CedulaCiudadaniaParserTest {

    private CedulaCiudadaniaParser parser;

    @BeforeEach
    void setUp() {
        parser = new CedulaCiudadaniaParser();
    }

    @Test
    @DisplayName("canParse should return false for null content")
    void testCanParseNull() {
        assertFalse(parser.canParse(null));
    }

    @Test
    @DisplayName("canParse should return false for short content")
    void testCanParseShort() {
        assertFalse(parser.canParse("SHORT"));
    }

    @Test
    @DisplayName("canParse should return false for content without names")
    void testCanParseNoNames() {
        String content = "0" + "0".repeat(159);
        assertFalse(parser.canParse(content));
    }

    @Test
    @DisplayName("canParse should return false for content without birth date")
    void testCanParseNoBirthDate() {
        // Create content with names but invalid birth date (non-numeric)
        String content = "0".repeat(58) + "PEREZ                  " + "0".repeat(23) + "JUAN                   " + "0".repeat(23) + "0" + "M" + "INVALID" + "0".repeat(10);
        assertFalse(parser.canParse(content));
    }

    @Test
    @DisplayName("canParse should return true for valid citizenship ID format")
    void testCanParseValid() {
        // Create valid format with names and birth date
        String content = "020316" + "1043" + "02" + "A".repeat(36) + 
                        "0000123456" + 
                        "PEREZ                  " + 
                        "GOMEZ                  " + 
                        "JUAN                   " + 
                        "CARLOS                 " + 
                        "0M19850625015001O+";
        assertTrue(parser.canParse(content));
    }

    @Test
    @DisplayName("parse should extract document number correctly")
    void testParseDocumentNumber() {
        String content = buildValidCedulaContent("0003146830", "MUNOZ", "LOVERA", "CAMILO", "ERNESTO", "M", "19810317");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("3146830", response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should extract names correctly")
    void testParseNames() {
        String content = buildValidCedulaContent("0001234567", "RODRIGUEZ", "PEREZ", "MARIA", "VICTORIA", "F", "19900515");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("RODRIGUEZ", response.getFirstSurname());
        assertEquals("PEREZ", response.getSecondSurname());
        assertEquals("MARIA", response.getFirstName());
        assertEquals("VICTORIA", response.getSecondName());
    }

    @Test
    @DisplayName("parse should build full name correctly")
    void testParseFullName() {
        String content = buildValidCedulaContent("0001234567", "RODRIGUEZ", "PEREZ", "MARIA", "VICTORIA", "F", "19900515");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("MARIA VICTORIA RODRIGUEZ PEREZ", response.getFullName());
    }

    @Test
    @DisplayName("parse should extract gender correctly")
    void testParseGender() {
        String content = buildValidCedulaContent("0001234567", "PEREZ", "GOMEZ", "JUAN", "CARLOS", "M", "19850625");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("M", response.getGender());
        assertEquals("Male", response.getGenderDescription());
    }

    @Test
    @DisplayName("parse should extract female gender correctly")
    void testParseFemaleGender() {
        String content = buildValidCedulaContent("0001234567", "PEREZ", "GOMEZ", "MARIA", "JOSE", "F", "19850625");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("F", response.getGender());
        assertEquals("Female", response.getGenderDescription());
    }

    @Test
    @DisplayName("parse should extract birth date correctly")
    void testParseBirthDate() {
        String content = buildValidCedulaContent("0001234567", "PEREZ", "GOMEZ", "JUAN", "CARLOS", "M", "19850625");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getBirthDate());
        assertEquals(LocalDate.of(1985, 6, 25), response.getBirthDate());
    }

    @Test
    @DisplayName("parse should extract blood type correctly")
    void testParseBloodType() {
        String content = buildValidCedulaContent("0001234567", "PEREZ", "GOMEZ", "JUAN", "CARLOS", "M", "19850625") + "O+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("O+", response.getBloodType());
    }

    @Test
    @DisplayName("parse should extract expedition date correctly")
    void testParseExpeditionDate() {
        String content = "150890" + "1043" + "02" + "A".repeat(36) + 
                        "0001234567" + 
                        padRight("PEREZ", 23) + 
                        padRight("GOMEZ", 23) + 
                        padRight("JUAN", 23) + 
                        padRight("CARLOS", 23) + 
                        "0M19850625015001O+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getExpeditionDate());
        assertEquals(LocalDate.of(1990, 8, 15), response.getExpeditionDate());
    }

    @Test
    @DisplayName("parse should set document type correctly")
    void testParseDocumentType() {
        String content = buildValidCedulaContent("0001234567", "PEREZ", "GOMEZ", "JUAN", "CARLOS", "M", "19850625");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_CIUDADANIA, response.getDocumentType());
        assertEquals("Cédula de Ciudadanía", response.getDocumentTypeDescription());
    }

    @Test
    @DisplayName("parse should set nationality as Colombian")
    void testParseNationality() {
        String content = buildValidCedulaContent("0001234567", "PEREZ", "GOMEZ", "JUAN", "CARLOS", "M", "19850625");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("Colombian", response.getNationality());
    }

    @Test
    @DisplayName("canParse should return false for invalid short content")
    void testParseInvalidContent() {
        // Content that is too short should not pass canParse validation
        String invalidContent = "INVALID_SHORT_CONTENT";
        
        assertFalse(parser.canParse(invalidContent));
    }

    @Test
    @DisplayName("parse should handle missing second name")
    void testParseMissingSecondName() {
        String content = buildValidCedulaContent("0001234567", "PEREZ", "GOMEZ", "JUAN", "", "M", "19850625");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("JUAN", response.getFirstName());
        assertNull(response.getSecondName());
        assertEquals("JUAN PEREZ GOMEZ", response.getFullName());
    }

    @Test
    @DisplayName("parse should handle missing second surname")
    void testParseMissingSecondSurname() {
        String content = buildValidCedulaContent("0001234567", "PEREZ", "", "JUAN", "CARLOS", "M", "19850625");
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("PEREZ", response.getFirstSurname());
        assertNull(response.getSecondSurname());
        assertEquals("JUAN CARLOS PEREZ", response.getFullName());
    }

    @Test
    @DisplayName("getDocumentType should return CEDULA_CIUDADANIA")
    void testGetDocumentType() {
        assertEquals(DocumentType.CEDULA_CIUDADANIA, parser.getDocumentType());
    }

    @Test
    @DisplayName("getPriority should return 100")
    void testGetPriority() {
        assertEquals(100, parser.getPriority());
    }

    // Helper methods
    private String buildValidCedulaContent(String docNumber, String surname1, String surname2, 
                                          String name1, String name2, String gender, String birthDate) {
        // Ensure document number is exactly 10 characters with leading zeros
        String paddedDocNumber = String.format("%010d", Long.parseLong(docNumber));
        
        return "020316" + // Expedition date (positions 0-6)
               "1043" +   // Place code (positions 6-10)
               "02" +     // Document type (positions 10-12)
               "A".repeat(36) + // Complementary data (positions 12-48) - 36 characters
               paddedDocNumber + // Document number (positions 48-58) - 10 characters
               padRight(surname1, 23) + // First surname (positions 58-81)
               padRight(surname2, 23) + // Second surname (positions 81-104)
               padRight(name1, 23) +    // First name (positions 104-127)
               padRight(name2, 23) +    // Second name (positions 127-150)
               "0" +                     // Additional code (position 150-151)
               gender +                  // Gender (position 151-152)
               birthDate +               // Birth date (positions 152-160)
               "015001" +                // Birth place code (positions 160-166)
               "O+";                     // Blood type (166+)
    }

    private String padRight(String text, int length) {
        if (text.length() >= length) {
            return text.substring(0, length);
        }
        return text + " ".repeat(length - text.length());
    }
}
