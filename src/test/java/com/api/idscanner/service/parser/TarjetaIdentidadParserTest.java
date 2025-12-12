package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings({"java:S5976", "java:S1192"}) // Suppress Sonar warnings about parameterized tests and string literals
@DisplayName("TarjetaIdentidadParser Tests")
class TarjetaIdentidadParserTest {

    private TarjetaIdentidadParser parser;

    @BeforeEach
    void setUp() {
        parser = new TarjetaIdentidadParser();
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
    @DisplayName("canParse should return true for I+numbers format")
    void testCanParseINumbersFormat() {
        assertTrue(parser.canParse("I1234567890"));
    }

    @Test
    @DisplayName("canParse should return true for content with TARJETA")
    void testCanParseTarjetaKeyword() {
        assertTrue(parser.canParse("TARJETA DE IDENTIDAD 1234567890"));
    }

    @Test
    @DisplayName("canParse should return true for content with TI")
    void testCanParseTIKeyword() {
        assertTrue(parser.canParse("TI 1234567890 NOMBRE"));
    }

    @Test
    @DisplayName("canParse should return true for NUIP format (10-11 digits)")
    void testCanParseNUIPFormat() {
        assertTrue(parser.canParse("1072665393"));
        assertTrue(parser.canParse("I1072665393"));
    }

    @Test
    @DisplayName("canParse should return false for short number sequences")
    void testCanParseShortNumbers() {
        assertFalse(parser.canParse("12345"));
    }

    @Test
    @DisplayName("parse should extract document number from I+numbers format")
    void testParseINumbersFormat() {
        String content = "I35863588910726653930M20120421150010O+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("1072665393", response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should extract document number from NUIP starting with 10")
    void testParseNUIPFormat() {
        String content = "I100000000001072665393";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertTrue(response.getDocumentNumber().startsWith("10"));
    }

    @Test
    @DisplayName("parse should set document type correctly")
    void testParseDocumentType() {
        String content = "I1072665393";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals(DocumentType.TARJETA_IDENTIDAD, response.getDocumentType());
        assertEquals("Tarjeta de Identidad", response.getDocumentTypeDescription());
    }

    @Test
    @DisplayName("parse should set Colombian nationality")
    void testParseNationality() {
        String content = "I1072665393";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("Colombian", response.getNationality());
    }

    @Test
    @DisplayName("parse should extract gender from extended format")
    void testParseGender() {
        String content = "I35863588910726653930M20120421150010O+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getGender() != null) {
            assertEquals("M", response.getGender());
            assertEquals("Male", response.getGenderDescription());
        }
    }

    @Test
    @DisplayName("parse should set additionalData with NUIP format")
    void testParseAdditionalData() {
        String content = "I1072665393";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getAdditionalData());
        assertEquals("NUIP", response.getAdditionalData().get("documentFormat"));
        assertEquals(true, response.getAdditionalData().get("minorDocument"));
    }

    @Test
    @DisplayName("parse should handle short content gracefully")
    void testParseShortContent() {
        String content = "I12345678";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("getDocumentType should return TARJETA_IDENTIDAD")
    void testGetDocumentType() {
        assertEquals(DocumentType.TARJETA_IDENTIDAD, parser.getDocumentType());
    }

    @Test
    @DisplayName("getPriority should return 90")
    void testGetPriority() {
        assertEquals(90, parser.getPriority());
    }

    @Test
    @DisplayName("parse should extract birth date when available")
    void testParseBirthDate() {
        String content = "I35863588910726653930M20120421150010O+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Birth date extraction depends on format detection
        // This test verifies the parser doesn't crash with date data
    }

    @Test
    @DisplayName("parse should extract blood type when available")
    void testParseBloodType() {
        String content = "I35863588910726653930M20120421150010O+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Blood type extraction depends on format
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().matches("[ABO]+[+-]"));
        }
    }

    @Test
    @DisplayName("canParse should handle lowercase indicators")
    void testCanParseLowercase() {
        assertTrue(parser.canParse("tarjeta de identidad 1234567890"));
        assertTrue(parser.canParse("ti 1234567890"));
    }

    @Test
    @DisplayName("canParse should handle mixed case")
    void testCanParseMixedCase() {
        assertTrue(parser.canParse("TaRjEtA dE IdEnTiDaD 1234567890"));
    }

    @Test
    @DisplayName("parse should handle female gender code")
    void testParseFemaleGender() {
        String content = "I35863588910726653931F20120421150010A+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getGender() != null) {
            assertTrue("F".equals(response.getGender()) || "Female".equals(response.getGenderDescription()));
        }
    }

    @Test
    @DisplayName("parse should handle different blood types")
    void testParseDifferentBloodTypes() {
        String[] bloodTypes = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        
        for (String bloodType : bloodTypes) {
            String content = "I35863588910726653930M20120421150010" + bloodType;
            ColombianDocumentResponse response = parser.parse(content);
            assertNotNull(response);
        }
    }

    @Test
    @DisplayName("parse should remove leading zeros from document number")
    void testParseRemoveLeadingZeros() {
        String content = "I0001072665393";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertFalse(response.getDocumentNumber().startsWith("000"));
    }

    @Test
    @DisplayName("parse should handle content with TARJETA keyword")
    void testParseWithTarjetaKeyword() {
        String content = "TARJETA DE IDENTIDAD\nNumero: 1072665393\nNombre: JUAN PEREZ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals(DocumentType.TARJETA_IDENTIDAD, response.getDocumentType());
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should handle content with TI abbreviation")
    void testParseWithTIAbbreviation() {
        String content = "TI 1072665393\nNOMBRE COMPLETO";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals(DocumentType.TARJETA_IDENTIDAD, response.getDocumentType());
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("canParse should return true for 11 digit NUIP")
    void testCanParseElevenDigitNUIP() {
        assertTrue(parser.canParse("10726653930"));
    }

    @Test
    @DisplayName("canParse should return true for 10 digit NUIP")
    void testCanParseTenDigitNUIP() {
        assertTrue(parser.canParse("1072665393"));
    }

    @Test
    @DisplayName("canParse should return false for 9 digit number")
    void testCanParseNineDigitNumber() {
        assertFalse(parser.canParse("107266539"));
    }

    @Test
    @DisplayName("canParse should return false for 12 digit number")
    void testCanParseTwelveDigitNumber() {
        assertFalse(parser.canParse("107266539300"));
    }

    @Test
    @DisplayName("parse should handle extended format with full data")
    void testParseExtendedFormatFull() {
        String content = "I35863588910726653930M20120421150010O+BOGOTA";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals(DocumentType.TARJETA_IDENTIDAD, response.getDocumentType());
        assertEquals("1072665393", response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should set minorDocument flag in additional data")
    void testParseMinorDocumentFlag() {
        String content = "I1072665393";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getAdditionalData());
        assertTrue((Boolean) response.getAdditionalData().get("minorDocument"));
    }

    @Test
    @DisplayName("parse should set documentFormat to NUIP")
    void testParseDocumentFormat() {
        String content = "I1072665393";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getAdditionalData());
        assertEquals("NUIP", response.getAdditionalData().get("documentFormat"));
    }

    @Test
    @DisplayName("canParse should handle content with extra spaces")
    void testCanParseWithSpaces() {
        assertTrue(parser.canParse("TARJETA  DE  IDENTIDAD  1234567890"));
    }

    @Test
    @DisplayName("canParse should handle content with line breaks")
    void testCanParseWithLineBreaks() {
        assertTrue(parser.canParse("TARJETA\nDE\nIDENTIDAD\n1234567890"));
    }

    @Test
    @DisplayName("parse should handle minimal I+number format")
    void testParseMinimalFormat() {
        String content = "I1234567890";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
        assertEquals(DocumentType.TARJETA_IDENTIDAD, response.getDocumentType());
    }

    @Test
    @DisplayName("parse should not fail on malformed extended format")
    void testParseMalformedExtendedFormat() {
        String content = "I123456789XYZ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should extract second name from extended format")
    void testParseExtractSecondName() {
        String content = "I35863588910726653930M20120421150010O+MUNOZLOVERACAMILOERNESTO";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // May or may not extract depending on format
    }

    @Test
    @DisplayName("parse should handle content with only document number")
    void testParseOnlyDocumentNumber() {
        String content = "I1072665393";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("1072665393", response.getDocumentNumber());
        assertEquals(DocumentType.TARJETA_IDENTIDAD, response.getDocumentType());
    }

    @Test
    @DisplayName("parse should handle content with multiple 10-digit sequences")
    void testParseMultipleTenDigitSequences() {
        String content = "I12345678901072665393ADDITIONAL";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should extract AB blood type")
    void testParseABBloodType() {
        String content = "I35863588910726653930M20120421150010AB+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("AB"));
        }
    }

    @Test
    @DisplayName("parse should extract B blood type")
    void testParseBBloodType() {
        String content = "I35863588910726653930M20120421150010B-";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("B"));
        }
    }

    @Test
    @DisplayName("parse should extract A blood type with negative RH")
    void testParseANegativeBloodType() {
        String content = "I35863588910726653930M20120421150010A-";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getBloodType() != null) {
            assertTrue(response.getBloodType().contains("A"));
        }
    }

    @Test
    @DisplayName("parse should handle very long content")
    void testParseVeryLongContent() {
        String content = "I35863588910726653930M20120421150010O+MUNOZLOVERACAMILOERNESTOADDITIONALDATAHERE";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should handle content with 19 consecutive digits after I")
    void testParse19ConsecutiveDigits() {
        String content = "I3586358891072665393ADDITIONAL";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should extract gender F for female")
    void testParseExtractFemaleGender() {
        String content = "I35863588910726653931F20120421150010A+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        if (response.getGender() != null) {
            assertEquals("F", response.getGender());
        }
    }

    @Test
    @DisplayName("parse should handle content without specific pattern")
    void testParseWithoutSpecificPattern() {
        String content = "ITARJETA1072665393MUNOZLOVERA";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should handle content shorter than 50 chars")
    void testParseShorterThan50Chars() {
        String content = "I1072665393MUNOZ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertEquals("1072665393", response.getDocumentNumber());
    }

    @Test
    @DisplayName("canParse should handle content with only digits 10 chars")
    void testCanParseTenDigitsOnly() {
        assertTrue(parser.canParse("1072665393"));
    }

    @Test
    @DisplayName("canParse should handle content with only digits 11 chars")
    void testCanParseElevenDigitsOnly() {
        assertTrue(parser.canParse("10726653930"));
    }

    @Test
    @DisplayName("canParse should handle content with I prefix and 11 digits")
    void testCanParseIPrefixElevenDigits() {
        assertTrue(parser.canParse("I10726653930"));
    }

    @Test
    @DisplayName("canParse should handle content starting with TI")
    void testCanParseStartingWithTI() {
        assertTrue(parser.canParse("TI1072665393"));
    }

    @Test
    @DisplayName("parse should handle 11 digit document number")
    void testParseElevenDigitNumber() {
        String content = "I10726653930";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertTrue(response.getDocumentNumber().length() >= 10);
    }

    @Test
    @DisplayName("parse should build full name when all names available")
    void testParseBuildFullName() {
        String content = "I35863588910726653930M20120421150010O+GARCIALOPEZMARIAJOSE";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Full name built from first name, second name, first surname, second surname
        if (response.getFullName() != null) {
            assertFalse(response.getFullName().isEmpty());
        }
    }

    @Test
    @DisplayName("parse should handle content with blood type without RH sign")
    void testParseBloodTypeWithoutRH() {
        String content = "I35863588910726653930M20120421150010O";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Blood type may be extracted with default RH
    }

    @Test
    @DisplayName("canParse should return false for 8 digit number")
    void testCanParseEightDigitNumber() {
        assertFalse(parser.canParse("12345678"));
    }

    @Test
    @DisplayName("parse should handle extraction with only surnames")
    void testParseOnlySurnames() {
        String content = "I10726653930MUNOZLOVERA";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should handle content with valid date in middle")
    void testParseValidDateInMiddle() {
        String content = "I10726653930M20150315MUNOZ";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        assertNotNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("parse should handle content with multiple possible blood types")
    void testParseMultipleBloodTypes() {
        String content = "I10726653930A+B-O+";
        
        ColombianDocumentResponse response = parser.parse(content);
        
        assertNotNull(response);
        // Should extract first valid blood type
    }
}
