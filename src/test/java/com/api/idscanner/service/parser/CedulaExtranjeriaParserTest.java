package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings({"java:S5976", "java:S1192"}) // Suppress Sonar warnings about parameterized tests and string literals
@DisplayName("CedulaExtranjeriaParser Tests")
class CedulaExtranjeriaParserTest {

    private CedulaExtranjeriaParser parser;

    @BeforeEach
    void setUp() {
        parser = new CedulaExtranjeriaParser();
    }

    @Test
    @DisplayName("Should parse foreigner ID with EXTRANJERIA indicator")
    void testParseWithExtranjeriaIndicator() {
        String rawContent = "REPUBLICA DE COLOMBIA\nCEDULA DE EXTRANJERIA\nNumero: 123456789\nVISA: TRABAJO\nPais: USA";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, response.getDocumentType());
        assertEquals("123456789", response.getDocumentNumber());
        assertNotNull(response.getForeignerInfo());
        assertEquals("Work", response.getForeignerInfo().getVisaType());
    }

    @Test
    @DisplayName("Should parse foreigner ID with CE indicator")
    void testParseWithCEIndicator() {
        String rawContent = "COLOMBIA\nCE 987654321\nVISA ESTUDIANTE\nVALIDO HASTA 2025";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, response.getDocumentType());
        assertEquals("987654321", response.getDocumentNumber());
        assertEquals("Student", response.getForeignerInfo().getVisaType());
    }

    @Test
    @DisplayName("Should parse foreigner ID with FOREIGNER indicator")
    void testParseWithForeignerIndicator() {
        String rawContent = "COLOMBIA FOREIGNER IDENTIFICATION\nID: 456789123\nVISA RESIDENTE\nOrigin Country";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, response.getDocumentType());
        assertEquals("456789123", response.getDocumentNumber());
        assertEquals("Resident", response.getForeignerInfo().getVisaType());
    }

    @Test
    @DisplayName("Should parse foreigner ID with VISA indicator")
    void testParseWithVisaIndicator() {
        String rawContent = "COLOMBIA\nVISA TURISTA\nNumero Documento: 111222333\nExpedicion: 2024";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, response.getDocumentType());
        assertEquals("111222333", response.getDocumentNumber());
        assertEquals("Tourist", response.getForeignerInfo().getVisaType());
    }

    @Test
    @DisplayName("Should parse foreigner ID with unknown visa type")
    void testParseWithUnknownVisaType() {
        String rawContent = "REPUBLICA DE COLOMBIA\nCEDULA DE EXTRANJERIA\nNumero: 555666777\nVISA ESPECIAL";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, response.getDocumentType());
        assertEquals("555666777", response.getDocumentNumber());
        assertNull(response.getForeignerInfo().getVisaType());
    }

    @Test
    @DisplayName("Should parse foreigner ID without visa type")
    void testParseWithoutVisaType() {
        String rawContent = "COLOMBIA CEDULA EXTRANJERIA\nNumero: 888999000\nExpedicion Bogota";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, response.getDocumentType());
        assertEquals("888999000", response.getDocumentNumber());
        assertNull(response.getForeignerInfo().getVisaType());
    }

    @Test
    @DisplayName("Should remove leading zeros from document number")
    void testRemoveLeadingZeros() {
        String rawContent = "CEDULA EXTRANJERIA\nCE 000123456\nVISA TRABAJO";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals("123456", response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should parse long document number")
    void testParseLongDocumentNumber() {
        String rawContent = "EXTRANJERIA\nNumero: 123456789012\nVISA RESIDENTE";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals("123456789012", response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should return null document number when not found")
    void testParseWithoutDocumentNumber() {
        String rawContent = "CEDULA EXTRANJERIA\nVISA TRABAJO\nSIN NUMERO";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertNull(response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should throw exception on invalid content")
    void testParseInvalidContent() {
        String rawContent = null;
        
        assertThrows(Exception.class, () -> parser.parse(rawContent));
    }

    @Test
    @DisplayName("Should identify foreigner ID with EXTRANJERIA keyword")
    void testCanParseWithExtranejeria() {
        String rawContent = "REPUBLICA DE COLOMBIA\nCEDULA DE EXTRANJERIA\nNumero: 123456789";
        
        assertTrue(parser.canParse(rawContent));
    }

    @Test
    @DisplayName("Should identify foreigner ID with accented EXTRANJERÍA")
    void testCanParseWithExtranjeriaAccent() {
        String rawContent = "REPUBLICA DE COLOMBIA\nCÉDULA DE EXTRANJERÍA\nNumero: 123456789";
        
        assertTrue(parser.canParse(rawContent));
    }

    @Test
    @DisplayName("Should identify foreigner ID with CE abbreviation")
    void testCanParseWithCE() {
        String rawContent = "COLOMBIA\nCE 987654321\nVISA ESTUDIANTE\nVALIDO HASTA 2025";
        
        assertTrue(parser.canParse(rawContent));
    }

    @Test
    @DisplayName("Should identify foreigner ID with FOREIGNER keyword")
    void testCanParseWithForeigner() {
        String rawContent = "COLOMBIA FOREIGNER IDENTIFICATION\nID: 456789123\nVISA RESIDENTE";
        
        assertTrue(parser.canParse(rawContent));
    }

    @Test
    @DisplayName("Should identify foreigner ID with VISA keyword")
    void testCanParseWithVisa() {
        String rawContent = "COLOMBIA VISA TURISTA\nNumero Documento: 111222333\nExpedicion: 2024";
        
        assertTrue(parser.canParse(rawContent));
    }

    @Test
    @DisplayName("Should not identify as foreigner ID when content is null")
    void testCanParseNullContent() {
        assertFalse(parser.canParse(null));
    }

    @Test
    @DisplayName("Should not identify as foreigner ID when content is too short")
    void testCanParseTooShort() {
        String rawContent = "CE 123";
        
        assertFalse(parser.canParse(rawContent));
    }

    @Test
    @DisplayName("Should not identify as foreigner ID when no indicators present")
    void testCanParseNoIndicators() {
        String rawContent = "Este es un texto muy largo sin ningun tipo de indicador relacionado con documentos oficiales o identificacion";
        
        assertFalse(parser.canParse(rawContent));
    }

    @Test
    @DisplayName("Should not identify as foreigner ID when LICENCIA is present with VISA")
    void testCanParseWithLicenciaAndVisa() {
        String rawContent = "LICENCIA DE CONDUCCION\nVISA MASTERCARD\nNumero: 123456789012345";
        
        assertFalse(parser.canParse(rawContent));
    }

    @Test
    @DisplayName("Should return CEDULA_EXTRANJERIA document type")
    void testGetDocumentType() {
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, parser.getDocumentType());
    }

    @Test
    @DisplayName("Should return priority 70")
    void testGetPriority() {
        assertEquals(70, parser.getPriority());
    }

    @Test
    @DisplayName("Should parse foreigner ID with lowercase indicators")
    void testParseWithLowercaseIndicators() {
        String rawContent = "republica de colombia\ncedula de extranjeria\nnumero: 123456789\nvisa: trabajo";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, response.getDocumentType());
        assertEquals("123456789", response.getDocumentNumber());
    }

    @Test
    @DisplayName("Should parse foreigner ID with mixed case")
    void testParseWithMixedCase() {
        String rawContent = "Colombia\nCeDuLa De ExTrAnJeRiA\nNUMERO: 987654321\nViSa: ReSiDeNtE";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, response.getDocumentType());
        assertEquals("987654321", response.getDocumentNumber());
        assertEquals("Resident", response.getForeignerInfo().getVisaType());
    }

    @Test
    @DisplayName("Should have additional data map")
    void testAdditionalDataMap() {
        String rawContent = "CEDULA EXTRANJERIA\nCE 123456789\nVISA TRABAJO";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertNotNull(response.getAdditionalData());
        assertTrue(response.getAdditionalData().isEmpty());
    }

    @Test
    @DisplayName("Should have foreigner info with null country")
    void testForeignerInfoWithNullCountry() {
        String rawContent = "CEDULA EXTRANJERIA\nCE 123456789\nVISA TRABAJO";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertNotNull(response.getForeignerInfo());
        assertNull(response.getForeignerInfo().getCountryOfOrigin());
    }

    @Test
    @DisplayName("Should have document type description")
    void testDocumentTypeDescription() {
        String rawContent = "CEDULA EXTRANJERIA\nCE 123456789\nVISA TRABAJO";
        
        ColombianDocumentResponse response = parser.parse(rawContent);
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_EXTRANJERIA.getDescription(), response.getDocumentTypeDescription());
    }
}
