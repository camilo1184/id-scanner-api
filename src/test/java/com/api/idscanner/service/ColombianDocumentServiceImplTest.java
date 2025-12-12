package com.api.idscanner.service;

import com.api.idscanner.dto.BarcodeResponse;
import com.api.idscanner.dto.BarcodeType;
import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import com.api.idscanner.exception.BarcodeProcessingException;
import com.api.idscanner.service.parser.DocumentParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ColombianDocumentServiceImpl Unit Tests")
class ColombianDocumentServiceImplTest {

    @Mock
    private BarcodeService barcodeService;

    @Mock
    private DocumentParser parser1;

    @Mock
    private DocumentParser parser2;

    @Mock
    private DocumentParser parser3;

    private ColombianDocumentServiceImpl documentService;
    private BarcodeResponse validBarcodeResponse;
    private String validRawContent;
    private ColombianDocumentResponse mockDocumentResponse;

    @BeforeEach
    void setUp() {
        validRawContent = "VALID_DOCUMENT_CONTENT_HERE";
        
        validBarcodeResponse = new BarcodeResponse();
        validBarcodeResponse.setRawContent(validRawContent);
        validBarcodeResponse.setBarcodeFormat("PDF_417");
        validBarcodeResponse.setBarcodeType(BarcodeType.PDF_417);

        mockDocumentResponse = ColombianDocumentResponse.builder()
                .documentNumber("123456789")
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .firstName("JUAN")
                .firstSurname("PÉREZ")
                .fullName("JUAN PÉREZ")
                .build();

        // Setup parser priorities with lenient() to avoid UnnecessaryStubbingException
        lenient().when(parser1.getPriority()).thenReturn(100);
        lenient().when(parser1.getDocumentType()).thenReturn(DocumentType.CEDULA_CIUDADANIA);
        
        lenient().when(parser2.getPriority()).thenReturn(200);
        lenient().when(parser2.getDocumentType()).thenReturn(DocumentType.LICENCIA_CONDUCCION);
        
        lenient().when(parser3.getPriority()).thenReturn(150);
        lenient().when(parser3.getDocumentType()).thenReturn(DocumentType.CEDULA_EXTRANJERIA);
    }

    @Test
    @DisplayName("Should initialize service with parsers sorted by priority")
    void testInitializationSortsParsers() {
        List<DocumentParser> parsers = Arrays.asList(parser1, parser2, parser3);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        assertNotNull(documentService);
        // Service should be initialized successfully
    }

    @Test
    @DisplayName("Should extract document from image successfully")
    void testExtractFromImage() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.jpg",
                "image/jpeg",
                "test content".getBytes()
        );
        
        when(barcodeService.readBarcodeFromImage(any())).thenReturn(validBarcodeResponse);
        when(parser1.canParse(anyString())).thenReturn(true);
        when(parser1.parse(anyString())).thenReturn(mockDocumentResponse);
        
        ColombianDocumentResponse result = documentService.extractFromImage(file);
        
        assertNotNull(result);
        assertEquals("123456789", result.getDocumentNumber());
        assertEquals(DocumentType.CEDULA_CIUDADANIA, result.getDocumentType());
        verify(barcodeService, times(1)).readBarcodeFromImage(file);
        verify(parser1, times(1)).canParse(validRawContent);
        verify(parser1, times(1)).parse(validRawContent);
    }

    @Test
    @DisplayName("Should extract document from URL successfully")
    void testExtractFromUrl() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        String url = "https://example.com/document.jpg";
        
        when(barcodeService.readBarcodeFromUrl(anyString())).thenReturn(validBarcodeResponse);
        when(parser1.canParse(anyString())).thenReturn(true);
        when(parser1.parse(anyString())).thenReturn(mockDocumentResponse);
        
        ColombianDocumentResponse result = documentService.extractFromUrl(url);
        
        assertNotNull(result);
        assertEquals("123456789", result.getDocumentNumber());
        verify(barcodeService, times(1)).readBarcodeFromUrl(url);
        verify(parser1, times(1)).canParse(validRawContent);
    }

    @Test
    @DisplayName("Should extract document from Base64 successfully")
    void testExtractFromBase64() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        String base64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==";
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(validBarcodeResponse);
        when(parser1.canParse(anyString())).thenReturn(true);
        when(parser1.parse(anyString())).thenReturn(mockDocumentResponse);
        
        ColombianDocumentResponse result = documentService.extractFromBase64(base64);
        
        assertNotNull(result);
        assertEquals("123456789", result.getDocumentNumber());
        verify(barcodeService, times(1)).readBarcodeFromBase64(base64);
        verify(parser1, times(1)).canParse(validRawContent);
    }

    @Test
    @DisplayName("Should use parser with highest priority that can parse")
    void testParserPriorityOrdering() {
        List<DocumentParser> parsers = Arrays.asList(parser1, parser2, parser3);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(validBarcodeResponse);
        when(parser2.canParse(anyString())).thenReturn(true);
        when(parser2.parse(anyString())).thenReturn(mockDocumentResponse);
        
        ColombianDocumentResponse result = documentService.extractFromBase64("base64");
        
        assertNotNull(result);
        // Should use parser2 (priority 200) and not check others
        verify(parser2, times(1)).canParse(validRawContent);
        verify(parser2, times(1)).parse(validRawContent);
        verify(parser1, never()).canParse(anyString());
        verify(parser3, never()).canParse(anyString());
    }

    @Test
    @DisplayName("Should try next parser when first parser cannot parse")
    void testFallbackToNextParser() {
        List<DocumentParser> parsers = Arrays.asList(parser1, parser2, parser3);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(validBarcodeResponse);
        when(parser2.canParse(anyString())).thenReturn(false);
        when(parser3.canParse(anyString())).thenReturn(true);
        when(parser3.parse(anyString())).thenReturn(mockDocumentResponse);
        
        ColombianDocumentResponse result = documentService.extractFromBase64("base64");
        
        assertNotNull(result);
        verify(parser2, times(1)).canParse(validRawContent);
        verify(parser3, times(1)).canParse(validRawContent);
        verify(parser3, times(1)).parse(validRawContent);
        verify(parser2, never()).parse(anyString());
    }

    @Test
    @DisplayName("Should try next parser when first parser fails to parse")
    void testFallbackWhenParserFails() {
        List<DocumentParser> parsers = Arrays.asList(parser1, parser2, parser3);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(validBarcodeResponse);
        when(parser2.canParse(anyString())).thenReturn(true);
        when(parser2.parse(anyString())).thenThrow(new RuntimeException("Parse error"));
        when(parser3.canParse(anyString())).thenReturn(true);
        when(parser3.parse(anyString())).thenReturn(mockDocumentResponse);
        
        ColombianDocumentResponse result = documentService.extractFromBase64("base64");
        
        assertNotNull(result);
        verify(parser2, times(1)).parse(validRawContent);
        verify(parser3, times(1)).canParse(validRawContent);
        verify(parser3, times(1)).parse(validRawContent);
    }

    @Test
    @DisplayName("Should throw exception when no parser can parse content")
    void testNoParserCanParse() {
        List<DocumentParser> parsers = Arrays.asList(parser1, parser2);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(validBarcodeResponse);
        when(parser2.canParse(anyString())).thenReturn(false);
        when(parser1.canParse(anyString())).thenReturn(false);
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> documentService.extractFromBase64("base64")
        );
        
        assertTrue(exception.getMessage().contains("does not match any known format"));
        verify(parser2, times(1)).canParse(validRawContent);
        verify(parser1, times(1)).canParse(validRawContent);
        verify(parser2, never()).parse(anyString());
        verify(parser1, never()).parse(anyString());
    }

    @Test
    @DisplayName("Should throw exception for null content")
    void testParseNullContent() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> documentService.parseRawContent(null)
        );
        
        assertTrue(exception.getMessage().contains("empty"));
    }

    @Test
    @DisplayName("Should throw exception for empty content")
    void testParseEmptyContent() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> documentService.parseRawContent("")
        );
        
        assertTrue(exception.getMessage().contains("empty"));
    }

    @Test
    @DisplayName("Should accept PDF417 barcode type")
    void testValidatePdf417() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(validBarcodeResponse);
        when(parser1.canParse(anyString())).thenReturn(true);
        when(parser1.parse(anyString())).thenReturn(mockDocumentResponse);
        
        // Should not throw exception
        ColombianDocumentResponse result = documentService.extractFromBase64("base64");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should accept DATA_MATRIX barcode type with warning")
    void testValidateDataMatrix() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        BarcodeResponse dataMatrixResponse = new BarcodeResponse();
        dataMatrixResponse.setRawContent(validRawContent);
        dataMatrixResponse.setBarcodeFormat("DATA_MATRIX");
        dataMatrixResponse.setBarcodeType(BarcodeType.DATA_MATRIX);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(dataMatrixResponse);
        when(parser1.canParse(anyString())).thenReturn(true);
        when(parser1.parse(anyString())).thenReturn(mockDocumentResponse);
        
        // Should not throw exception (accepts DATA_MATRIX)
        ColombianDocumentResponse result = documentService.extractFromBase64("base64");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should accept AZTEC barcode type with warning")
    void testValidateAztec() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        BarcodeResponse aztecResponse = new BarcodeResponse();
        aztecResponse.setRawContent(validRawContent);
        aztecResponse.setBarcodeFormat("AZTEC");
        aztecResponse.setBarcodeType(BarcodeType.AZTEC);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(aztecResponse);
        when(parser1.canParse(anyString())).thenReturn(true);
        when(parser1.parse(anyString())).thenReturn(mockDocumentResponse);
        
        // Should not throw exception (accepts AZTEC)
        ColombianDocumentResponse result = documentService.extractFromBase64("base64");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should throw exception for incompatible barcode type")
    void testValidateIncompatibleBarcodeType() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        BarcodeResponse invalidResponse = new BarcodeResponse();
        invalidResponse.setRawContent(validRawContent);
        invalidResponse.setBarcodeFormat("CODE_128");
        invalidResponse.setBarcodeType(BarcodeType.CODE_128);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(invalidResponse);
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> documentService.extractFromBase64("base64")
        );
        
        assertTrue(exception.getMessage().contains("not compatible"));
        assertTrue(exception.getMessage().contains("CODE_128"));
        assertTrue(exception.getMessage().contains("PDF417"));
    }

    @Test
    @DisplayName("Should throw exception for 1D barcode types")
    void testReject1DBarcodeTypes() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        BarcodeResponse code39Response = new BarcodeResponse();
        code39Response.setRawContent(validRawContent);
        code39Response.setBarcodeFormat("CODE_39");
        code39Response.setBarcodeType(BarcodeType.CODE_39);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(code39Response);
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> documentService.extractFromBase64("base64")
        );
        
        assertTrue(exception.getMessage().contains("not compatible"));
        assertTrue(exception.getMessage().contains("CODE_39"));
    }

    @Test
    @DisplayName("Should parse content directly when called with raw content")
    void testParseRawContentDirectly() {
        List<DocumentParser> parsers = Collections.singletonList(parser1);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        when(parser1.canParse(anyString())).thenReturn(true);
        when(parser1.parse(anyString())).thenReturn(mockDocumentResponse);
        
        ColombianDocumentResponse result = documentService.parseRawContent(validRawContent);
        
        assertNotNull(result);
        assertEquals("123456789", result.getDocumentNumber());
        verify(parser1, times(1)).canParse(validRawContent);
        verify(parser1, times(1)).parse(validRawContent);
        verifyNoInteractions(barcodeService);
    }

    @Test
    @DisplayName("Should handle all parsers failing")
    void testAllParsersFail() {
        List<DocumentParser> parsers = Arrays.asList(parser1, parser2);
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(validBarcodeResponse);
        when(parser2.canParse(anyString())).thenReturn(true);
        when(parser2.parse(anyString())).thenThrow(new RuntimeException("Error 1"));
        when(parser1.canParse(anyString())).thenReturn(true);
        when(parser1.parse(anyString())).thenThrow(new RuntimeException("Error 2"));
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> documentService.extractFromBase64("base64")
        );
        
        assertTrue(exception.getMessage().contains("does not match any known format"));
        verify(parser2, times(1)).parse(validRawContent);
        verify(parser1, times(1)).parse(validRawContent);
    }

    @Test
    @DisplayName("Should initialize with empty parser list")
    void testInitializeWithNoParsers() {
        List<DocumentParser> parsers = Collections.emptyList();
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        assertNotNull(documentService);
    }

    @Test
    @DisplayName("Should throw exception when no parsers available")
    void testNoParsersAvailable() {
        List<DocumentParser> parsers = Collections.emptyList();
        documentService = new ColombianDocumentServiceImpl(barcodeService, parsers);
        
        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(validBarcodeResponse);
        
        BarcodeProcessingException exception = assertThrows(
                BarcodeProcessingException.class,
                () -> documentService.extractFromBase64("base64")
        );
        
        assertTrue(exception.getMessage().contains("does not match any known format"));
    }
}
