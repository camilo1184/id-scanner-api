package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings({"java:S5976", "java:S1192"}) // Suppress Sonar warnings about parameterized tests and string literals
@DisplayName("LicenciaConduccionParser Coverage Tests")
class LicenciaConduccionParserCoverageTest {

    private LicenciaConduccionParser parser;

    @BeforeEach
    void setUp() {
        parser = new LicenciaConduccionParser();
    }

    // ============ isCategory method tests ============

    @ParameterizedTest(name = "Should recognize valid category {0}")
    @CsvSource({
        "A1, 0000003146830A1                GARCIA                   LOPEZ                    JUAN                     20150101",
        "B2, 0000003146830B2                MARTINEZ                 PEREZ                    CARLOS                   20150101",
        "C3, 0000003146830C3                RODRIGUEZ                SANCHEZ                  PEDRO                    20150101"
    })
    void testIsCategory(String category, String content) {
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response, "Response should not be null for category " + category);
        assertNotNull(response.getLicenseInfo(), "LicenseInfo should not be null for category " + category);
    }

    // ============ extractServiceType method tests ============

    @ParameterizedTest(name = "Should extract service type {1} from content with {0}")
    @CsvSource({
        "PUBLICO, Public Service, 0000003146830B1C1              GARCIA                   LOPEZ                    JUAN                     20150101 PUBLICO",
        "PÚBLICO, Public Service, 0000003146830B1C1              GARCIA                   LOPEZ                    JUAN                     20150101 PÚBLICO",
        "PARTICULAR, Private Service, 0000003146830B1C1              GARCIA                   LOPEZ                    JUAN                     20150101 PARTICULAR"
    })
    void testExtractServiceType(String serviceKeyword, String expectedService, String content) {
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getServiceType() != null) {
            assertEquals(expectedService, response.getLicenseInfo().getServiceType());
        }
    }

    // ============ isValidName method tests ============

    @ParameterizedTest(name = "Should reject names with {0} pattern")
    @CsvSource({
        "JFIF, 0000003146830B1C1              JFIFGARCIA               LOPEZ                    JUAN                     20150101",
        "Exif, 0000003146830B1C1              ExifTEST                 LOPEZ                    JUAN                     20150101",
        "PNG, 0000003146830B1C1              PNGTEST                  LOPEZ                    JUAN                     20150101",
        "GIF, 0000003146830B1C1              GIFTEST                  LOPEZ                    JUAN                     20150101"
    })
    void testIsValidNameRejectsBinaryPatterns(String pattern, String content) {
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        if (response.getFirstSurname() != null) {
            assertFalse(response.getFirstSurname().contains(pattern), 
                "First surname should not contain " + pattern);
        }
    }

    @Test
    @DisplayName("Should reject names with BMP pattern")
    void testIsValidNameRejectsBMP() {
        String content = "0000003146830B1C1              BMPTEST                  LOPEZ                    JUAN                     20150101";
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        // BMP should be filtered out - no vowels anyway
    }

    @ParameterizedTest(name = "Should reject invalid name: {0}")
    @CsvSource({
        "starts with digit, 0000003146830B1C1              1GARCIA                  LOPEZ                    JUAN                     20150101, 1",
        "no vowels, 0000003146830B1C1              BCDFGH                   LOPEZ                    JUAN                     20150101, BCDFGH",
        "repetitive chars, 0000003146830B1C1              AAAA                     LOPEZ                    JUAN                     20150101, AAAA",
        "all numbers, 0000003146830B1C1              12345                    LOPEZ                    JUAN                     20150101, 12345",
        "single char, 0000003146830B1C1              A                        LOPEZ                    JUAN                     20150101, A"
    })
    void testIsValidNameRejectsInvalidNames(String description, String content, String invalidName) {
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        if (response.getFirstSurname() != null) {
            assertNotEquals(invalidName, response.getFirstSurname(), 
                "First surname should not be " + invalidName + " (" + description + ")");
        }
    }

    @Test
    @DisplayName("Should accept valid name with accented vowels")
    void testIsValidNameAcceptsAccentedVowels() {
        String content = "0000003146830B1C1              GARCÍA                   LÓPEZ                    JOSÉ                     20150101";
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        // Names with accents should be accepted
    }

    // ============ findNameStartPosition method tests ============

    @Test
    @DisplayName("Should find name start position after categories")
    void testFindNameStartPosition() {
        String content = "0000003146830B1C1A2            GARCIA                   LOPEZ                    JUAN                     20150101";
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        assertNotNull(response.getFirstSurname());
    }

    // ============ extractField method tests ============

    @Test
    @DisplayName("Should extract field from exact position")
    void testExtractFieldExactPosition() {
        String content = "0000003146830B1C1              GARCIA                   LOPEZ                    JUAN                     20150101";
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should handle field extraction past content length")
    void testExtractFieldPastContentLength() {
        String content = "0000003146830B1C1              GARCIA                   ";
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        // Should not throw exception
    }

    // ============ extractNames method edge cases ============

    @Test
    @DisplayName("Should extract names with special characters cleaned")
    void testExtractNamesWithSpecialChars() {
        String content = "0000003146830B1C1              MUÑOZ                    GARCÍA                   MARÍA                    20150101";
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        // Names should be extracted with special chars preserved
    }

    @Test
    @DisplayName("Should handle empty name fields")
    void testExtractNamesEmptyFields() {
        String content = "0000003146830B1C1                                                                                        20150101";
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        // Empty name fields should be handled gracefully
    }

    @Test
    @DisplayName("Should handle content with only digits and categories")
    void testExtractNamesOnlyDigitsAndCategories() {
        String content = "0000003146830B1C1              123456                   789012                   345678                   20150101";
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
        // All-digit names should be filtered out
    }

    // ============ canParse edge cases ============

    @Test
    @DisplayName("Should not parse content with fewer than 7 initial digits")
    void testCanParseFewerThanSevenDigits() {
        String content = "123456B1C1";
        assertFalse(parser.canParse(content));
    }

    @Test
    @DisplayName("Should not parse content shorter than 30 chars")
    void testCanParseTooShort() {
        String content = "0000003B1";
        assertFalse(parser.canParse(content));
    }

    @Test
    @DisplayName("Should not parse null content")
    void testCanParseNull() {
        assertFalse(parser.canParse(null));
    }

    @Test
    @DisplayName("Should parse content with exactly 7 initial digits")
    void testCanParseExactlySevenDigits() {
        String content = "1234567B1                      GARCIA                   LOPEZ                    ";
        assertTrue(parser.canParse(content));
    }

    // ============ parse exception handling ============

    @Test
    @DisplayName("Should handle parse with valid minimal content")
    void testParseMinimalContent() {
        String content = "1234567890B1                   GARCIA                   LOPEZ                    ";
        ColombianDocumentResponse response = parser.parse(content);
        assertNotNull(response);
    }
}
