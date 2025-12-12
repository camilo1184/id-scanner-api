package com.api.idscanner.service.parser;

import com.api.idscanner.constants.Constants;
import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings({"java:S5976", "java:S1192"}) // Suppress Sonar warnings about parameterized tests and string literals
@DisplayName("BaseDocumentParser Tests")
class BaseDocumentParserTest {

    private TestDocumentParser parser;

    @BeforeEach
    void setUp() {
        parser = new TestDocumentParser();
    }

    @Test
    @DisplayName("extractAndTrim should extract and trim substring correctly")
    void testExtractAndTrim() {
        String content = "  TEST CONTENT  ";
        String result = parser.extractAndTrim(content, 2, 14);
        assertEquals("TEST CONTENT", result);
    }

    @Test
    @DisplayName("extractAndTrim should handle out of bounds gracefully")
    void testExtractAndTrimOutOfBounds() {
        String content = "SHORT";
        String result = parser.extractAndTrim(content, 0, 100);
        assertEquals("SHORT", result);
    }

    @Test
    @DisplayName("extractAndTrim should return empty string when start is beyond length")
    void testExtractAndTrimStartBeyondLength() {
        String content = "TEST";
        String result = parser.extractAndTrim(content, 10, 20);
        assertEquals(Constants.EMPTY_STRING, result);
    }

    @Test
    @DisplayName("extractAndTrim should return empty string when content is null")
    void testExtractAndTrimNullContent() {
        String result = parser.extractAndTrim(null, 0, 5);
        assertEquals(Constants.EMPTY_STRING, result);
    }

    @Test
    @DisplayName("extractDocumentNumber should remove leading zeros")
    void testExtractDocumentNumber() {
        String content = "0000123456ABCD";
        String result = parser.extractDocumentNumber(content, 0, 10);
        assertEquals("123456", result);
    }

    @Test
    @DisplayName("extractDocumentNumber should not remove all zeros")
    void testExtractDocumentNumberAllZeros() {
        String content = "0000000000ABCD";
        String result = parser.extractDocumentNumber(content, 0, 10);
        assertEquals("0", result);
    }

    @Test
    @DisplayName("parseGender should convert M to Male")
    void testParseGenderMale() {
        String result = parser.parseGender("M");
        assertEquals("Male", result);
    }

    @Test
    @DisplayName("parseGender should convert F to Female")
    void testParseGenderFemale() {
        String result = parser.parseGender("F");
        assertEquals("Female", result);
    }

    @Test
    @DisplayName("parseGender should handle lowercase")
    void testParseGenderLowercase() {
        assertEquals("Male", parser.parseGender("m"));
        assertEquals("Female", parser.parseGender("f"));
    }

    @Test
    @DisplayName("parseGender should return original code for unknown values")
    void testParseGenderUnknown() {
        String result = parser.parseGender("X");
        assertEquals("X", result);
    }

    @Test
    @DisplayName("parseGender should return null for null input")
    void testParseGenderNull() {
        assertNull(parser.parseGender(null));
    }

    @Test
    @DisplayName("parseDate should parse date with correct formatter")
    void testParseDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDate result = parser.parseDate("15031990", formatter);
        assertEquals(LocalDate.of(1990, 3, 15), result);
    }

    @Test
    @DisplayName("parseDate should return null for invalid date")
    void testParseDateInvalid() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDate result = parser.parseDate("99999999", formatter);
        assertNull(result);
    }

    @Test
    @DisplayName("parseDate should return null for null input")
    void testParseDateNull() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
        assertNull(parser.parseDate(null, formatter));
    }

    @Test
    @DisplayName("parseDate should return null for empty string")
    void testParseDateEmpty() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
        assertNull(parser.parseDate("", formatter));
    }

    @Test
    @DisplayName("parseBirthDate should parse YYYYMMDD format")
    void testParseBirthDateYYYYMMDD() {
        LocalDate result = parser.parseBirthDate("19850625");
        assertEquals(LocalDate.of(1985, 6, 25), result);
    }

    @Test
    @DisplayName("parseBirthDate should parse DDMMYYYY format")
    void testParseBirthDateDDMMYYYY() {
        LocalDate result = parser.parseBirthDate("25061985");
        assertEquals(LocalDate.of(1985, 6, 25), result);
    }

    @Test
    @DisplayName("parseBirthDate should return null for short string")
    void testParseBirthDateShort() {
        assertNull(parser.parseBirthDate("1985"));
    }

    @Test
    @DisplayName("parseBirthDate should return null for null input")
    void testParseBirthDateNull() {
        assertNull(parser.parseBirthDate(null));
    }

    @Test
    @DisplayName("buildFullName should combine all name components")
    void testBuildFullNameComplete() {
        String result = parser.buildFullName("Juan", "Carlos", "Perez", "Lopez");
        assertEquals("Juan Carlos Perez Lopez", result);
    }

    @Test
    @DisplayName("buildFullName should handle missing second name")
    void testBuildFullNameNoSecondName() {
        String result = parser.buildFullName("Juan", null, "Perez", "Lopez");
        assertEquals("Juan Perez Lopez", result);
    }

    @Test
    @DisplayName("buildFullName should handle missing second surname")
    void testBuildFullNameNoSecondSurname() {
        String result = parser.buildFullName("Juan", "Carlos", "Perez", null);
        assertEquals("Juan Carlos Perez", result);
    }

    @Test
    @DisplayName("buildFullName should handle only first name and surname")
    void testBuildFullNameMinimal() {
        String result = parser.buildFullName("Juan", "", "Perez", "");
        assertEquals("Juan Perez", result);
    }

    @Test
    @DisplayName("buildFullName should return null when all components are empty")
    void testBuildFullNameAllEmpty() {
        String result = parser.buildFullName("", "", "", "");
        assertNull(result);
    }

    @Test
    @DisplayName("buildFullName should return null when all components are null")
    void testBuildFullNameAllNull() {
        String result = parser.buildFullName(null, null, null, null);
        assertNull(result);
    }

    @Test
    @DisplayName("isLikelyName should return true for valid names")
    void testIsLikelyNameValid() {
        assertTrue(parser.isLikelyName("JUAN"));
        assertTrue(parser.isLikelyName("MARIA"));
        assertTrue(parser.isLikelyName("RODRIGUEZ"));
    }

    @Test
    @DisplayName("isLikelyName should return false for consonant-only codes")
    void testIsLikelyNameConsonantsOnly() {
        assertFalse(parser.isLikelyName("BCDFGH"));
        assertFalse(parser.isLikelyName("XYZ"));
    }

    @Test
    @DisplayName("isLikelyName should return false for short strings")
    void testIsLikelyNameShort() {
        assertFalse(parser.isLikelyName("AB"));
        assertFalse(parser.isLikelyName("X"));
    }

    @Test
    @DisplayName("isLikelyName should return false for null")
    void testIsLikelyNameNull() {
        assertFalse(parser.isLikelyName(null));
    }

    @Test
    @DisplayName("extractBloodType should find O+")
    void testExtractBloodTypeOPositive() {
        String content = "123456789O+ABCD";
        String result = parser.extractBloodType(content, 9);
        assertEquals("O+", result);
    }

    @Test
    @DisplayName("extractBloodType should find AB-")
    void testExtractBloodTypeABNegative() {
        String content = "123456789AB-XYZ";
        String result = parser.extractBloodType(content, 9);
        assertEquals("AB-", result);
    }

    @Test
    @DisplayName("extractBloodType should find A+ with space")
    void testExtractBloodTypeWithSpace() {
        String content = "123456789A +XYZ";
        String result = parser.extractBloodType(content, 9);
        assertEquals("A+", result);
    }

    @Test
    @DisplayName("extractBloodType should return null when not found")
    void testExtractBloodTypeNotFound() {
        String content = "123456789XYZABC";
        String result = parser.extractBloodType(content, 9);
        assertNull(result);
    }

    @Test
    @DisplayName("extractBloodType should return null when content is too short")
    void testExtractBloodTypeShortContent() {
        String content = "123";
        String result = parser.extractBloodType(content, 5);
        assertNull(result);
    }

    @Test
    @DisplayName("extractBloodType should return null for null content")
    void testExtractBloodTypeNullContent() {
        assertNull(parser.extractBloodType(null, 0));
    }

    @Test
    @DisplayName("cleanName should fix Ñ encoding issues")
    void testCleanNameFixÑ() {
        String result = parser.cleanName("MUÃOZ");
        assertEquals("MUÑOZ", result);
        
        // Also test ÃO pattern
        String result2 = parser.cleanName("PEÃALOZA");
        assertNotNull(result2);
        // After cleaning, it should have removed or replaced Ã
        assertFalse(result2.contains("Ã"));
    }

    @Test
    @DisplayName("cleanName should fix accented vowels")
    void testCleanNameAccents() {
        String result = parser.cleanName("JOSÃ\u0089");
        assertTrue(result.contains("É") || result.equals("JOSÉ"));
    }

    @Test
    @DisplayName("cleanName should remove control characters")
    void testCleanNameControlChars() {
        String result = parser.cleanName("JUAN\u0001\u0002CARLOS");
        // Control characters are removed, but no space is added between words
        assertEquals("JUANCARLOS", result);
    }

    @Test
    @DisplayName("cleanName should normalize multiple spaces")
    void testCleanNameMultipleSpaces() {
        String result = parser.cleanName("JUAN    CARLOS");
        assertEquals("JUAN CARLOS", result);
    }

    @Test
    @DisplayName("cleanName should return null for null input")
    void testCleanNameNull() {
        assertNull(parser.cleanName(null));
    }

    @Test
    @DisplayName("cleanName should return null for empty result")
    void testCleanNameEmpty() {
        String result = parser.cleanName("   ");
        assertNull(result);
    }

    // Test implementation class
    static class TestDocumentParser extends BaseDocumentParser {
        @Override
        public boolean canParse(String rawContent) {
            return true;
        }

        @Override
        public ColombianDocumentResponse parse(String rawContent) {
            return null;
        }

        @Override
        public DocumentType getDocumentType() {
            return DocumentType.UNKNOWN;
        }

        @Override
        public int getPriority() {
            return 0;
        }
    }
}
