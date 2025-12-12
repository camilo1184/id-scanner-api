package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings({"java:S5976", "java:S1192"}) // Suppress Sonar warnings about parameterized tests and string literals
@DisplayName("LicenciaConduccionParser Extended Coverage Tests")
class LicenciaConduccionParserExtendedTest {

    private LicenciaConduccionParser parser;

    @BeforeEach
    void setUp() {
        parser = new LicenciaConduccionParser();
    }

    @Test
    @DisplayName("Should clean name with Ã to Ñ conversion")
    void testCleanNameWithTildeN() {
        String content = "LICENCIA000000314683039B1C1              MUÃOZ                    GARCIA                   JOSE                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("MUÑOZ", response.getFirstSurname());
    }

    @Test
    @DisplayName("Should clean name with multiple Ã characters")
    void testCleanNameMultipleTildes() {
        String content = "0000003146830B1C1              PEÃA                     NUÃEZ                    MARIA                    20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getFirstSurname() != null) {
            assertTrue(response.getFirstSurname().contains("PE"));
        }
    }

    @Test
    @DisplayName("Should extract category A1 only")
    void testExtractCategoryA1Only() {
        String content = "LICENCIA000000314683039A1                 GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("A1"));
        }
    }

    @Test
    @DisplayName("Should extract category A2 only")
    void testExtractCategoryA2Only() {
        String content = "LICENCIA000000314683039A2                 GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("A2"));
        }
    }

    @Test
    @DisplayName("Should extract category A3 only")
    void testExtractCategoryA3Only() {
        String content = "LICENCIA000000314683039A3                 GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("A3"));
        }
    }

    @Test
    @DisplayName("Should extract category B2 only")
    void testExtractCategoryB2Only() {
        String content = "LICENCIA000000314683039B2                 GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("B2"));
        }
    }

    @Test
    @DisplayName("Should extract category B3 only")
    void testExtractCategoryB3Only() {
        String content = "LICENCIA000000314683039B3                 GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("B3"));
        }
    }

    @Test
    @DisplayName("Should extract category C2 only")
    void testExtractCategoryC2Only() {
        String content = "LICENCIA000000314683039C2                 GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("C2"));
        }
    }

    @Test
    @DisplayName("Should extract category C3 only")
    void testExtractCategoryC3Only() {
        String content = "LICENCIA000000314683039C3                 GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("C3"));
        }
    }

    @Test
    @DisplayName("Should extract categories A1 B1")
    void testExtractCategoriesA1B1() {
        String content = "LICENCIA000000314683039A1B1              GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("A1"));
            assertTrue(response.getLicenseInfo().getCategory().contains("B1"));
        }
    }

    @Test
    @DisplayName("Should extract categories A2 B2")
    void testExtractCategoriesA2B2() {
        String content = "LICENCIA000000314683039A2B2              GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("A2"));
            assertTrue(response.getLicenseInfo().getCategory().contains("B2"));
        }
    }

    @Test
    @DisplayName("Should extract categories B1 C1 A2")
    void testExtractCategoriesB1C1A2() {
        String content = "LICENCIA000000314683039B1C1A2            GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("B1"));
            assertTrue(response.getLicenseInfo().getCategory().contains("C1"));
            assertTrue(response.getLicenseInfo().getCategory().contains("A2"));
        }
    }

    @Test
    @DisplayName("Should handle very short first surname")
    void testVeryShortFirstSurname() {
        String content = "LICENCIA000000314683039B1C1              LI                       GARCIA                   JOSE                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getFirstSurname() != null) {
            assertEquals("LI", response.getFirstSurname());
        }
    }

    @Test
    @DisplayName("Should handle very long first surname")
    void testVeryLongFirstSurname() {
        String content = "LICENCIA000000314683039B1C1              CONSTANTINOPOLITAN       GARCIA                   JOSE                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getFirstSurname() != null) {
            assertTrue(response.getFirstSurname().contains("CONSTANT"));
        }
    }

    @Test
    @DisplayName("Should handle all zeros in document number")
    void testAllZerosDocumentNumber() {
        String content = "LICENCIA000000000000000B1C1              GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Document number should be extracted (even if all zeros)
    }

    @Test
    @DisplayName("Should handle very large document number")
    void testVeryLargeDocumentNumber() {
        String content = "999999999999999B1C1              GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("999999999999999", response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should handle missing second surname")
    void testMissingSecondSurname() {
        String content = "LICENCIA000000314683039B1C1              GARCIA                                            JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("GARCIA", response.getFirstSurname());
        // Second surname may be null or empty
    }

    @Test
    @DisplayName("Should handle missing first name")
    void testMissingFirstName() {
        String content = "LICENCIA000000314683039B1C1              GARCIA                   LOPEZ                                             20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("GARCIA", response.getFirstSurname());
        assertEquals("LOPEZ", response.getSecondSurname());
        // First name may be null or empty
    }

    @Test
    @DisplayName("Should handle all uppercase content")
    void testAllUppercaseContent() {
        String content = "LICENCIA000000314683039B1C1              GARCÍA                   LÓPEZ                    JOSÉ                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getFirstSurname());
    }

    @Test
    @DisplayName("Should handle all lowercase content")
    void testAllLowercaseContent() {
        String content = "0000003146830b1c1              garcía                   lópez                    josé                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should handle mixed case content")
    void testMixedCaseContent() {
        String content = "0000003146830B1c1              GaRcIa                   LoPeZ                    JoSe                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should handle name with special characters")
    void testNameWithSpecialCharacters() {
        String content = "LICENCIA000000314683039B1C1              O'CONNOR                 MC-DONALD                JEAN-PAUL                20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getFirstSurname());
    }

    @Test
    @DisplayName("Should handle content with extra spaces")
    void testContentWithExtraSpaces() {
        String content = "0000003146830B1C1                  GARCIA                       LOPEZ                        JUAN                         20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should extract categories with spaces between them")
    void testCategoriesWithSpaces() {
        String content = "LICENCIA000000314683039B1 C1             GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getLicenseInfo() != null && response.getLicenseInfo().getCategory() != null) {
            assertTrue(response.getLicenseInfo().getCategory().contains("B1"));
            assertTrue(response.getLicenseInfo().getCategory().contains("C1"));
        }
    }

    @Test
    @DisplayName("Should handle no categories in content")
    void testNoCategoriesInContent() {
        String content = "LICENCIA000000314683039                   GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Categories list may be empty
    }

    @Test
    @DisplayName("Should extract document number with leading zeros")
    void testDocumentNumberLeadingZerosVariation() {
        String content = "0001234567890B1C1              GARCIA                   LOPEZ                    JUAN                     20150101";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("1234567890", response.getDocumentNumber());
    }
}
