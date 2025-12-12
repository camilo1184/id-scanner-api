package com.api.idscanner.service;

import com.api.idscanner.dto.BarcodeResponse;
import com.api.idscanner.dto.BarcodeType;
import com.api.idscanner.dto.ColombianIdResponse;
import com.api.idscanner.exception.BarcodeProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ColombianIdServiceImpl Unit Tests")
class ColombianIdServiceImplTest {

    @Mock
    private BarcodeService barcodeService;

    @InjectMocks
    private ColombianIdServiceImpl colombianIdService;

    private BarcodeResponse validBarcodeResponse;
    private String validRawContent;

    @BeforeEach
    void setUp() {
        // Contenido válido de una cédula colombiana (basado en la estructura documentada)
        // Ejemplo: 020316104302A         021074178292      157821120003146830MUÑOZ                  LOVERA                 CAMILO                 ERNESTO                0M19810317015001O+ 2
        validRawContent = "020316104302A         021074178292      157821120003146830MUÑOZ                  LOVERA                 CAMILO                 ERNESTO                0M19810317015001O+ 2";
        
        validBarcodeResponse = new BarcodeResponse();
        validBarcodeResponse.setRawContent(validRawContent);
        validBarcodeResponse.setBarcodeFormat("PDF_417");
        validBarcodeResponse.setBarcodeType(BarcodeType.PDF_417);
    }

    @Test
    @DisplayName("Should extract Colombian ID from image successfully")
    void testExtractFromImage() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cedula.jpg",
                "image/jpeg",
                "test content".getBytes()
        );
        
        when(barcodeService.readBarcodeFromImage(any())).thenReturn(validBarcodeResponse);
        
        ColombianIdResponse result = colombianIdService.extractFromImage(file);
        
        assertNotNull(result);
        assertEquals("3146830", result.getDocumentNumber());
        assertEquals("CAMILO", result.getFirstName());
        assertEquals("MUÑOZ", result.getFirstSurname());
        verify(barcodeService, times(1)).readBarcodeFromImage(file);
    }

    @Test
    @DisplayName("Should extract Colombian ID from URL successfully")
    void testExtractFromUrl() {
        String url = "https://example.com/cedula.jpg";
        when(barcodeService.readBarcodeFromUrl(anyString())).thenReturn(validBarcodeResponse);
        
        ColombianIdResponse result = colombianIdService.extractFromUrl(url);
        
        assertNotNull(result);
        assertEquals("3146830", result.getDocumentNumber());
        verify(barcodeService, times(1)).readBarcodeFromUrl(url);
    }

    @Test
    @DisplayName("Should extract Colombian ID from Base64 successfully")
    void testExtractFromBase64() {
        String base64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==";
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(validBarcodeResponse);
        
        ColombianIdResponse result = colombianIdService.extractFromBase64(base64);
        
        assertNotNull(result);
        assertEquals("3146830", result.getDocumentNumber());
        verify(barcodeService, times(1)).readBarcodeFromBase64(base64);
    }

    @Test
    @DisplayName("Should throw exception when barcode is not PDF417")
    void testValidatePdf417NotPdf417() {
        BarcodeResponse invalidResponse = new BarcodeResponse();
        invalidResponse.setRawContent(validRawContent);
        invalidResponse.setBarcodeFormat("CODE_128");
        invalidResponse.setBarcodeType(BarcodeType.CODE_128);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(invalidResponse);
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> colombianIdService.extractFromBase64("base64")
        );
        
        assertTrue(exception.getMessage().contains("PDF417"));
        assertTrue(exception.getMessage().contains("CODE_128"));
    }

    @Test
    @DisplayName("Should parse raw content successfully")
    void testParseRawContentSuccess() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        assertNotNull(result);
        assertEquals("3146830", result.getDocumentNumber());
        assertEquals("CAMILO", result.getFirstName());
        assertEquals("ERNESTO", result.getSecondName());
        assertEquals("MUÑOZ", result.getFirstSurname());
        assertEquals("LOVERA", result.getSecondSurname());
        assertEquals("CAMILO ERNESTO MUÑOZ LOVERA", result.getFullName());
        assertEquals("M", result.getGender());
        assertEquals("Masculino", result.getGenderDescription());
        assertEquals(LocalDate.of(1981, 3, 17), result.getBirthDate());
        assertEquals("O+", result.getBloodType());
        assertEquals("Cédula de Ciudadanía", result.getDocumentType());
    }

    @Test
    @DisplayName("Should parse content with female gender")
    void testParseGenderFemale() {
        String femaleContent = validRawContent.substring(0, 151) + "F" + validRawContent.substring(152);
        
        ColombianIdResponse result = colombianIdService.parseRawContent(femaleContent);
        
        assertEquals("F", result.getGender());
        assertEquals("Femenino", result.getGenderDescription());
    }

    @Test
    @DisplayName("Should parse content without second name")
    void testParseWithoutSecondName() {
        String contentNoSecondName = "020316104302A         021074178292      157821120003146830MUÑOZ                  LOVERA                 CAMILO                                        0M19810317015001O+ 2";
        
        ColombianIdResponse result = colombianIdService.parseRawContent(contentNoSecondName);
        
        assertNotNull(result);
        assertEquals("CAMILO", result.getFirstName());
        assertNull(result.getSecondName());
        assertEquals("CAMILO MUÑOZ LOVERA", result.getFullName());
    }

    @Test
    @DisplayName("Should parse content without second surname")
    void testParseWithoutSecondSurname() {
        String contentNoSecondSurname = "020316104302A         021074178292      157821120003146830MUÑOZ                                         CAMILO                 ERNESTO                0M19810317015001O+ 2";
        
        ColombianIdResponse result = colombianIdService.parseRawContent(contentNoSecondSurname);
        
        assertNotNull(result);
        assertEquals("MUÑOZ", result.getFirstSurname());
        assertNull(result.getSecondSurname());
        assertEquals("CAMILO ERNESTO MUÑOZ", result.getFullName());
    }

    @Test
    @DisplayName("Should remove leading zeros from document number")
    void testRemoveLeadingZeros() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        // El número real es 0003146830, debe mostrarse como 3146830 sin ceros a la izquierda
        assertEquals("3146830", result.getDocumentNumber());
    }

    @Test
    @DisplayName("Should parse different blood types")
    void testParseBloodTypes() {
        String[] bloodTypes = {"O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"};
        
        for (String bloodType : bloodTypes) {
            // Asegurar suficiente espacio después del tipo de sangre
            String content = validRawContent.substring(0, 166) + bloodType + "        ";
            ColombianIdResponse result = colombianIdService.parseRawContent(content);
            assertEquals(bloodType, result.getBloodType(), "Failed for blood type: " + bloodType);
        }
    }

    @Test
    @DisplayName("Should parse blood type with spaces")
    void testParseBloodTypeWithSpaces() {
        String content = validRawContent.substring(0, 166) + "A + 2";
        ColombianIdResponse result = colombianIdService.parseRawContent(content);
        assertEquals("A+", result.getBloodType());
    }

    @Test
    @DisplayName("Should parse expedition date correctly")
    void testParseExpeditionDate() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        // 020316 = 02/03/2016
        assertNotNull(result.getExpeditionDate());
        assertEquals(2, result.getExpeditionDate().getDayOfMonth());
        assertEquals(3, result.getExpeditionDate().getMonthValue());
        assertEquals(2016, result.getExpeditionDate().getYear());
    }

    @Test
    @DisplayName("Should parse birth date correctly")
    void testParseBirthDate() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        // 19810317 = 1981-03-17
        assertNotNull(result.getBirthDate());
        assertEquals(17, result.getBirthDate().getDayOfMonth());
        assertEquals(3, result.getBirthDate().getMonthValue());
        assertEquals(1981, result.getBirthDate().getYear());
    }

    @Test
    @DisplayName("Should include expedition place code")
    void testExpeditionPlace() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        assertNotNull(result.getExpeditionPlace());
        assertEquals("1043", result.getExpeditionPlace());
    }

    @Test
    @DisplayName("Should include birth place code")
    void testBirthPlace() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        assertNotNull(result.getBirthPlace());
        assertEquals("015001", result.getBirthPlace());
    }

    @Test
    @DisplayName("Should include additional info with NIT")
    void testAdditionalInfo() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        assertNotNull(result.getAdditionalInfo());
        assertNotNull(result.getAdditionalInfo().getNit());
        assertNotNull(result.getAdditionalInfo().getVerificationCode());
    }

    @Test
    @DisplayName("Should throw exception for null content")
    void testParseNullContent() {
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> colombianIdService.parseRawContent(null)
        );
        
        assertTrue(exception.getMessage().contains("cédula colombiana válida"));
        assertTrue(exception.getMessage().contains("Longitud mínima requerida: 160"));
    }

    @Test
    @DisplayName("Should throw exception for short content")
    void testParseShortContent() {
        String shortContent = "123456789";
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> colombianIdService.parseRawContent(shortContent)
        );
        
        assertTrue(exception.getMessage().contains("Longitud mínima requerida: 160"));
        assertTrue(exception.getMessage().contains("recibida: 9"));
    }

    @Test
    @DisplayName("Should throw exception for content exactly 159 characters")
    void testParseContentJustUnderMinimum() {
        String shortContent = "A".repeat(159);
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> colombianIdService.parseRawContent(shortContent)
        );
        
        assertTrue(exception.getMessage().contains("recibida: 159"));
    }

    @Test
    @DisplayName("Should parse content with exactly 160 characters")
    void testParseContentMinimumLength() {
        String minContent = validRawContent.substring(0, 160);
        
        ColombianIdResponse result = colombianIdService.parseRawContent(minContent);
        
        assertNotNull(result);
        assertEquals("3146830", result.getDocumentNumber());
    }

    @Test
    @DisplayName("Should handle content longer than expected")
    void testParseLongContent() {
        String longContent = validRawContent + "EXTRA_DATA_HERE_1234567890";
        
        ColombianIdResponse result = colombianIdService.parseRawContent(longContent);
        
        assertNotNull(result);
        assertEquals("3146830", result.getDocumentNumber());
        assertNotNull(result.getAdditionalInfo().getFingerprint());
    }

    @Test
    @DisplayName("Should handle invalid date formats gracefully")
    void testParseInvalidDates() {
        // Fecha de expedición inválida (posición 0-6)
        String invalidExpDate = "999999" + validRawContent.substring(6);
        
        ColombianIdResponse result = colombianIdService.parseRawContent(invalidExpDate);
        
        assertNotNull(result);
        assertNull(result.getExpeditionDate());
    }

    @Test
    @DisplayName("Should handle invalid birth date format gracefully")
    void testParseInvalidBirthDate() {
        // Fecha de nacimiento inválida (posición 152-160)
        String invalidBirthDate = validRawContent.substring(0, 152) + "99999999" + validRawContent.substring(160);
        
        ColombianIdResponse result = colombianIdService.parseRawContent(invalidBirthDate);
        
        assertNotNull(result);
        assertNull(result.getBirthDate());
    }

    @Test
    @DisplayName("Should parse unknown gender code as-is")
    void testParseUnknownGender() {
        String unknownGender = validRawContent.substring(0, 151) + "X" + validRawContent.substring(152);
        
        ColombianIdResponse result = colombianIdService.parseRawContent(unknownGender);
        
        assertEquals("X", result.getGender());
        assertEquals("X", result.getGenderDescription());
    }

    @Test
    @DisplayName("Should build full name with all components")
    void testBuildFullNameComplete() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        String expectedFullName = "CAMILO ERNESTO MUÑOZ LOVERA";
        assertEquals(expectedFullName, result.getFullName());
    }

    @Test
    @DisplayName("Should build full name without optional components")
    void testBuildFullNameMinimal() {
        String minimalContent = "020316104302A         021074178292      157821120003146830GARCÍA                                         JUAN                                          0M19810317015001O+ 2";
        
        ColombianIdResponse result = colombianIdService.parseRawContent(minimalContent);
        
        assertEquals("JUAN GARCÍA", result.getFullName());
    }

    @Test
    @DisplayName("Should trim whitespace from extracted fields")
    void testTrimWhitespace() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        // Todos los campos deben estar sin espacios extras
        assertEquals("CAMILO", result.getFirstName());
        assertEquals("ERNESTO", result.getSecondName());
        assertEquals("MUÑOZ", result.getFirstSurname());
        assertEquals("LOVERA", result.getSecondSurname());
        
        // No debe haber espacios al inicio o final
        assertFalse(result.getFirstName().startsWith(" "));
        assertFalse(result.getFirstName().endsWith(" "));
    }

    @Test
    @DisplayName("Should handle special characters in names")
    void testParseNamesWithSpecialCharacters() {
        String specialChars = "020316104302A         021074178292      157821120003146830MUÑOZ                  O'BRIEN                JOSÉ                   MARÍA                  0F19900101015001A+ 2";
        
        ColombianIdResponse result = colombianIdService.parseRawContent(specialChars);
        
        assertNotNull(result);
        assertEquals("MUÑOZ", result.getFirstSurname());
        assertEquals("O'BRIEN", result.getSecondSurname());
        assertEquals("JOSÉ", result.getFirstName());
        assertEquals("MARÍA", result.getSecondName());
    }

    @Test
    @DisplayName("Should set document type as Cédula de Ciudadanía")
    void testDocumentType() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        assertEquals("Cédula de Ciudadanía", result.getDocumentType());
    }

    @Test
    @DisplayName("Should extract verification code")
    void testVerificationCode() {
        ColombianIdResponse result = colombianIdService.parseRawContent(validRawContent);
        
        assertNotNull(result.getAdditionalInfo().getVerificationCode());
        assertFalse(result.getAdditionalInfo().getVerificationCode().isEmpty());
    }

    @Test
    @DisplayName("Should handle edge case blood type patterns")
    void testEdgeCaseBloodTypes() {
        // Caso: sin tipo de sangre claro
        String noBloodType = validRawContent.substring(0, 166) + "XXX";
        ColombianIdResponse result = colombianIdService.parseRawContent(noBloodType);
        
        assertNotNull(result);
        // Debería intentar extraer algo o devolver el valor extraído
        // El método extractBloodType siempre devuelve algo (al menos bloodSection.trim())
        assertTrue(result.getBloodType() == null || !result.getBloodType().isEmpty());
    }
}
