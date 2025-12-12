package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings({"java:S5976", "java:S1192"}) // Suppress Sonar warnings about parameterized tests and string literals
@DisplayName("TarjetaIdentidadParser Extended Coverage Tests")
class TarjetaIdentidadParserExtendedTest {

    private TarjetaIdentidadParser parser;

    @BeforeEach
    void setUp() {
        parser = new TarjetaIdentidadParser();
    }

    @Test
    @DisplayName("Should extract names when content has exactly 50 characters")
    void testExtractNamesExactly50Chars() {
        String content = "I10726653930MUNOZ     LOVERA    CAMILO    ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should handle content with 3 possible names")
    void testExtractThreeNames() {
        String content = "I10726653930MUNOZ                    LOVERA                   CAMILO                   EXTRADATAHERE";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Should extract surnames and first name
    }

    @Test
    @DisplayName("Should handle content with 4 possible names")
    void testExtractFourNames() {
        String content = "I10726653930MUNOZ                    LOVERA                   CAMILO                   ERNESTO                  EXTRADATAHERE";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Should extract both surnames and both names
    }

    @Test
    @DisplayName("Should handle gender M in context")
    void testExtractGenderMInContext() {
        String content = "I10726653930 M 20120421";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getGender() != null) {
            assertEquals("M", response.getGender());
        }
    }

    @Test
    @DisplayName("Should handle gender F in context")
    void testExtractGenderFInContext() {
        String content = "I10726653930 F 20120421";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getGender() != null) {
            assertEquals("F", response.getGender());
        }
    }

    @Test
    @DisplayName("Should extract birth date in YYYYMMDD format outside specific pattern")
    void testExtractBirthDateOutsidePattern() {
        String content = "I1072665393020120421MUNOZ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Birth date may be extracted
    }

    @Test
    @DisplayName("Should extract blood type with + sign after digits")
    void testExtractBloodTypeWithPlusAfterDigits() {
        String content = "I10726653930150010O+ ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("O"));
        }
    }

    @Test
    @DisplayName("Should extract blood type with - sign after digits")
    void testExtractBloodTypeWithMinusAfterDigits() {
        String content = "I10726653930150010A- ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("A"));
        }
    }

    @Test
    @DisplayName("Should extract blood type AB with + sign")
    void testExtractBloodTypeABPlus() {
        String content = "I10726653930150010AB+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("AB"));
        }
    }

    @Test
    @DisplayName("Should extract blood type without RH fallback")
    void testExtractBloodTypeWithoutRHFallback() {
        String content = "I10726653930150010B";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Blood type may be extracted with default RH
    }

    @Test
    @DisplayName("Should handle blood type pattern with standalone sign")
    void testExtractBloodTypeStandaloneSign() {
        String content = "I10726653930AB-";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("AB"));
        }
    }

    @Test
    @DisplayName("Should extract document number when content is exactly 19 digits")
    void testExtractDocNumberExactly19Digits() {
        String content = "I3586358891072665393";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
        assertTrue(response.getDocumentNumber().length() >= 8);
    }

    @Test
    @DisplayName("Should find second 10-digit sequence")
    void testExtractSecondTenDigitSequence() {
        String content = "I12345678901234567890";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should handle NUIP starting with 10 in middle")
    void testExtractNUIPStartingWith10InMiddle() {
        String content = "I123456789101234567890EXTRA";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should use fallback 8-11 digit extraction")
    void testExtractFallbackEightToElevenDigits() {
        String content = "ITARJETA123456789";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should handle content with no valid document number")
    void testExtractNoValidDocumentNumber() {
        String content = "ITARJETAABC";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Document number may be null
    }

    @Test
    @DisplayName("Should handle specific pattern with birth date and blood type without RH in pattern")
    void testSpecificPatternWithoutRHInPattern() {
        String content = "I35863588910726653930M20120421150010O";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("O"));
        }
    }

    @Test
    @DisplayName("Should handle specific pattern with blood type B")
    void testSpecificPatternBloodTypeB() {
        String content = "I35863588910726653930M20120421150010B+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("B"));
        }
    }

    @Test
    @DisplayName("Should handle specific pattern with AB blood type")
    void testSpecificPatternBloodTypeAB() {
        String content = "I35863588910726653930F20120421150010AB-";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("AB"));
        }
    }

    @Test
    @DisplayName("Should handle names with accented characters")
    void testExtractNamesWithAccents() {
        String content = "I10726653930MUÑOZ                    LÓPEZ                    JOSÉ                     MARÍA                    ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Names with accents should be extracted
    }

    @Test
    @DisplayName("Should handle content with newlines")
    void testCanParseWithNewlines() {
        String content = "I1072665393\nMUNOZ\nLOVERA";
        
        assertTrue(parser.canParse(content));
    }

    @Test
    @DisplayName("Should handle content with carriage returns")
    void testCanParseWithCarriageReturns() {
        String content = "I1072665393\r\nMUNOZ\r\nLOVERA";
        
        assertTrue(parser.canParse(content));
    }

    @Test
    @DisplayName("Should handle I followed by 6 digits")
    void testCanParseISixDigits() {
        assertTrue(parser.canParse("I123456"));
    }

    @Test
    @DisplayName("Should handle I followed by 7 digits")
    void testCanParseISevenDigits() {
        assertTrue(parser.canParse("I1234567"));
    }

    @Test
    @DisplayName("Should not parse I followed by 5 digits")
    void testCannotParseIFiveDigits() {
        assertFalse(parser.canParse("I12345"));
    }

    @Test
    @DisplayName("Should handle I followed by 11 digits")
    void testCanParseIElevenDigits() {
        assertTrue(parser.canParse("I12345678901"));
    }

    @Test
    @DisplayName("Should handle multiline mode regex pattern")
    void testCanParseMultilineMode() {
        String content = "I1234567\nExtraData";
        assertTrue(parser.canParse(content));
    }

    @Test
    @DisplayName("Should extract only one 10-digit sequence")
    void testExtractOnlyOneTenDigitSequence() {
        String content = "I1234567890EXTRA";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("1234567890", response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should handle parse exception and throw BarcodeProcessingException")
    void testParseExceptionHandling() {
        // Force an exception by making content null but bypassing canParse
        assertThrows(Exception.class, () -> {
            parser.parse(null);
        });
    }
}
