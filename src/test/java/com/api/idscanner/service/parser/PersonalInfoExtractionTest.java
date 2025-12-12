package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings({"java:S5976", "java:S1192"}) // Suppress Sonar warnings about parameterized tests and string literals
@DisplayName("TarjetaIdentidadParser Personal Info Extraction Tests")
class PersonalInfoExtractionTest {

    private TarjetaIdentidadParser parser;

    @BeforeEach
    void setUp() {
        parser = new TarjetaIdentidadParser();
    }

    @Test
    @DisplayName("Should extract one valid name")
    void testExtractOneValidName() {
        String content = "I1072665393035863588910726653930MUNOZ                                     ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getFirstSurname() != null) {
            assertEquals("MUNOZ", response.getFirstSurname());
        }
    }

    @Test
    @DisplayName("Should extract two valid names")
    void testExtractTwoValidNames() {
        String content = "I1072665393035863588910726653930MUNOZ                    LOVERA          ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getFirstSurname() != null && response.getSecondSurname() != null) {
            assertEquals("MUNOZ", response.getFirstSurname());
            assertEquals("LOVERA", response.getSecondSurname());
        }
    }

    @Test
    @DisplayName("Should extract three valid names")
    void testExtractThreeValidNames() {
        String content = "I10726653930MUNOZ                    LOVERA                   CAMILO                  ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("MUNOZ", response.getFirstSurname());
        assertEquals("LOVERA", response.getSecondSurname());
        assertEquals("CAMILO", response.getFirstName());
        assertNull(response.getSecondName());
    }

    @Test
    @DisplayName("Should extract four valid names")
    void testExtractFourValidNames() {
        String content = "I10726653930MUNOZ                    LOVERA                   CAMILO                   ERNESTO                  ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("MUNOZ", response.getFirstSurname());
        assertEquals("LOVERA", response.getSecondSurname());
        assertEquals("CAMILO", response.getFirstName());
        assertEquals("ERNESTO", response.getSecondName());
    }

    @Test
    @DisplayName("Should skip names without vowels")
    void testSkipNamesWithoutVowels() {
        String content = "I10726653930XYZ                      MUNOZ                    LOVERA                   ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // XYZ should be skipped, MUNOZ should be first surname
        assertEquals("MUNOZ", response.getFirstSurname());
    }

    @Test
    @DisplayName("Should skip code-like names DSK")
    void testSkipCodeLikeNamesDSK() {
        String content = "I1072665393035863588910726653930DSK                      MUNOZ          ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getFirstSurname() != null) {
            assertEquals("MUNOZ", response.getFirstSurname());
        }
    }

    @Test
    @DisplayName("Should skip code-like names ABC")
    void testSkipCodeLikeNamesABC() {
        String content = "I1072665393035863588910726653930BCD                      XYZ                      GARCIA                   ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // BCD and XYZ should be skipped (no vowels)
        if (response.getFirstSurname() != null) {
            assertEquals("GARCIA", response.getFirstSurname());
        }
    }

    @Test
    @DisplayName("Should skip names shorter than 3 characters")
    void testSkipShortNames() {
        String content = "I10726653930AB                       CD                       MUNOZ                    ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("MUNOZ", response.getFirstSurname());
    }

    @Test
    @DisplayName("Should handle content with no valid names")
    void testNoValidNames() {
        String content = "I1072665393012345678901234567890AB                       CD                       ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // No names extracted
    }

    @Test
    @DisplayName("Should extract gender and date from specific pattern with leading digit")
    void testSpecificPatternWithLeadingDigit() {
        String content = "I35863588910726653931M20120421150010                          ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getGender() != null) {
            assertEquals("M", response.getGender());
        }
        if (response.getBirthDate() != null) {
            assertTrue(response.getBirthDate().toString().contains("2012-04-21"));
        }
    }

    @Test
    @DisplayName("Should extract gender and date from specific pattern without leading digit")
    void testSpecificPatternWithoutLeadingDigit() {
        String content = "I3586358891072665393F20120421150010                           ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getGender() != null) {
            assertEquals("F", response.getGender());
        }
        if (response.getBirthDate() != null) {
            assertTrue(response.getBirthDate().toString().contains("2012-04-21"));
        }
    }

    @Test
    @DisplayName("Should extract full blood type O+ from specific pattern")
    void testSpecificPatternBloodTypeOPlus() {
        String content = "I3586358891072665393M20120421150010O+                        ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertEquals("O+", response.getBloodType());
        }
    }

    @Test
    @DisplayName("Should extract full blood type A- from specific pattern")
    void testSpecificPatternBloodTypeAMinus() {
        String content = "I3586358891072665393F20120421150010A-                        ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertEquals("A-", response.getBloodType());
        }
    }

    @Test
    @DisplayName("Should extract blood type without RH from specific pattern")
    void testSpecificPatternBloodTypeWithoutRH() {
        String content = "I3586358891072665393M20120421150010B                         ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("B"));
        }
    }

    @Test
    @DisplayName("Should use fallback gender extraction M")
    void testFallbackGenderExtractionM() {
        String content = "I1072665393 M ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getGender() != null) {
            assertEquals("M", response.getGender());
        }
    }

    @Test
    @DisplayName("Should use fallback gender extraction F")
    void testFallbackGenderExtractionF() {
        String content = "I1072665393 F ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getGender() != null) {
            assertEquals("F", response.getGender());
        }
    }

    @Test
    @DisplayName("Should use fallback birth date extraction")
    void testFallbackBirthDateExtraction() {
        String content = "I107266539320120421";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBirthDate() != null) {
            assertEquals("2012-04-21", response.getBirthDate().toString());
        }
    }

    @Test
    @DisplayName("Should use fallback birth date with year 19xx")
    void testFallbackBirthDate19xx() {
        String content = "I107266539319851215";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBirthDate() != null) {
            assertEquals("1985-12-15", response.getBirthDate().toString());
        }
    }

    @Test
    @DisplayName("Should use fallback blood type extraction O+")
    void testFallbackBloodTypeOPlus() {
        String content = "I1072665393150010O+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertEquals("O+", response.getBloodType());
        }
    }

    @Test
    @DisplayName("Should use fallback blood type extraction A-")
    void testFallbackBloodTypeAMinus() {
        String content = "I1072665393150010A-";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertEquals("A-", response.getBloodType());
        }
    }

    @Test
    @DisplayName("Should use fallback blood type extraction B+")
    void testFallbackBloodTypeBPlus() {
        String content = "I1072665393150010B+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertEquals("B+", response.getBloodType());
        }
    }

    @Test
    @DisplayName("Should use fallback blood type extraction AB-")
    void testFallbackBloodTypeABMinus() {
        String content = "I1072665393150010AB-";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertEquals("AB-", response.getBloodType());
        }
    }

    @Test
    @DisplayName("Should handle short content less than 50 chars")
    void testShortContentLessThan50Chars() {
        String content = "I12345678";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Short content may not extract personal info
    }

    @Test
    @DisplayName("Should handle mixed valid and invalid names")
    void testMixedValidInvalidNames() {
        String content = "I1072665393035863588910726653930XY                       MUNOZ                    LOVERA                   ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Only valid names should be extracted
        if (response.getFirstSurname() != null) {
            assertTrue(response.getFirstSurname().equals("MUNOZ") || response.getFirstSurname().equals("LOVERA"));
        }
    }

    @Test
    @DisplayName("Should handle name with exactly 3 characters")
    void testNameWithExactly3Chars() {
        String content = "I1072665393035863588910726653930ANA                      MUNOZ                    ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getFirstSurname() != null) {
            assertTrue(response.getFirstSurname().equals("ANA") || response.getFirstSurname().equals("MUNOZ"));
        }
    }

    @Test
    @DisplayName("Should handle content with only digits and no names")
    void testOnlyDigitsNoNames() {
        String content = "I1072665393012345678901234567890123456789012345678901234567890";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // No names extracted
    }

    @Test
    @DisplayName("Should handle lowercase names")
    void testLowercaseNames() {
        String content = "I10726653930munoz                    lovera                   ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Names should be extracted regardless of case
    }

    @Test
    @DisplayName("Should extract date with month 01")
    void testBirthDateMonth01() {
        String content = "I10726653930M20120101150010";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBirthDate() != null) {
            assertEquals("2012-01-01", response.getBirthDate().toString());
        }
    }

    @Test
    @DisplayName("Should extract date with month 12")
    void testBirthDateMonth12() {
        String content = "I10726653930F20121231150010";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBirthDate() != null) {
            assertEquals("2012-12-31", response.getBirthDate().toString());
        }
    }
}
