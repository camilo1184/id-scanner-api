package com.api.idscanner.service;

import com.api.idscanner.dto.BarcodeGenerateRequest;
import com.api.idscanner.dto.BarcodeType;
import com.api.idscanner.exception.BarcodeProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BarcodeService Tests")
class BarcodeServiceTest {

    private BarcodeServiceImpl barcodeService;

    @BeforeEach
    void setUp() {
        barcodeService = new BarcodeServiceImpl();
    }

    @Test
    @DisplayName("readBarcodeFromBase64 should throw exception for null input")
    void testReadBarcodeFromBase64Null() {
        assertThrows(Exception.class, 
            () -> barcodeService.readBarcodeFromBase64(null));
    }

    @Test
    @DisplayName("readBarcodeFromBase64 should throw exception for empty input")
    void testReadBarcodeFromBase64Empty() {
        assertThrows(Exception.class, 
            () -> barcodeService.readBarcodeFromBase64(""));
    }

    @Test
    @DisplayName("readBarcodeFromBase64 should throw exception for invalid Base64")
    void testReadBarcodeFromBase64Invalid() {
        assertThrows(BarcodeProcessingException.class, 
            () -> barcodeService.readBarcodeFromBase64("INVALID_BASE64!!!"));
    }

    @Test
    @DisplayName("readBarcodeFromImage should throw exception for null file")
    void testReadBarcodeFromImageNull() {
        assertThrows(Exception.class, 
            () -> barcodeService.readBarcodeFromImage(null));
    }

    @Test
    @DisplayName("readBarcodeFromImage should throw exception for empty file")
    void testReadBarcodeFromImageEmpty() {
        MockMultipartFile emptyFile = new MockMultipartFile(
            "file", "test.png", "image/png", new byte[0]);
        
        assertThrows(BarcodeProcessingException.class, 
            () -> barcodeService.readBarcodeFromImage(emptyFile));
    }

    @Test
    @DisplayName("readBarcodeFromUrl should throw exception for null URL")
    void testReadBarcodeFromUrlNull() {
        assertThrows(Exception.class, 
            () -> barcodeService.readBarcodeFromUrl(null));
    }

    @Test
    @DisplayName("readBarcodeFromUrl should throw exception for invalid URL")
    void testReadBarcodeFromUrlInvalid() {
        assertThrows(BarcodeProcessingException.class, 
            () -> barcodeService.readBarcodeFromUrl("not-a-valid-url"));
    }

    @Test
    @DisplayName("generateBarcode should throw exception for null request")
    void testGenerateBarcodeNull() {
        assertThrows(Exception.class, 
            () -> barcodeService.generateBarcode(null));
    }

    @Test
    @DisplayName("generateBarcode should generate CODE_128 barcode")
    void testGenerateBarcodeCode128() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setContent("TEST123");
        request.setWidth(300);
        request.setHeight(100);
        request.setMargin(10);
        
        String result = barcodeService.generateBarcode(request);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        // Verify it's valid Base64
        assertDoesNotThrow(() -> Base64.getDecoder().decode(result));
    }

    @Test
    @DisplayName("generateBarcode should generate DATA_MATRIX barcode")
    void testGenerateBarcodeDataMatrix() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.DATA_MATRIX);
        request.setContent("https://example.com");
        request.setWidth(300);
        request.setHeight(300);
        request.setMargin(10);
        
        String result = barcodeService.generateBarcode(request);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertDoesNotThrow(() -> Base64.getDecoder().decode(result));
    }

    @Test
    @DisplayName("generateBarcode should generate EAN_13 barcode")
    void testGenerateBarcodeEAN13() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.EAN_13);
        request.setContent("5901234123457");
        request.setWidth(300);
        request.setHeight(100);
        request.setMargin(10);
        
        String result = barcodeService.generateBarcode(request);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertDoesNotThrow(() -> Base64.getDecoder().decode(result));
    }

    @Test
    @DisplayName("generateBarcode should handle default dimensions")
    void testGenerateBarcodeDefaultDimensions() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setContent("TEST");
        // Width and height will be set by default
        
        String result = barcodeService.generateBarcode(request);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("readBarcodeFromBase64 should handle data URL prefix")
    void testReadBarcodeFromBase64WithPrefix() {
        String base64WithPrefix = "data:image/png;base64,iVBORw0KGgoAAAANS";
        
        // Should not throw exception for invalid data, should throw for "no barcode found"
        assertThrows(BarcodeProcessingException.class, 
            () -> barcodeService.readBarcodeFromBase64(base64WithPrefix));
    }

    @Test
    @DisplayName("generateBarcode should throw exception for empty content")
    void testGenerateBarcodeEmptyContent() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setContent("");
        request.setWidth(300);
        request.setHeight(100);
        
        assertThrows(IllegalArgumentException.class, 
            () -> barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("generateBarcode should throw exception for invalid EAN_13 content")
    void testGenerateBarcodeInvalidEAN13() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.EAN_13);
        request.setContent("123"); // EAN_13 requires 13 digits
        request.setWidth(300);
        request.setHeight(100);
        
        assertThrows(BarcodeProcessingException.class, 
            () -> barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("generateBarcode should throw exception for invalid EAN_8 content")
    void testGenerateBarcodeInvalidEAN8() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.EAN_8);
        request.setContent("12"); // EAN_8 requires 8 digits
        request.setWidth(300);
        request.setHeight(100);
        
        assertThrows(BarcodeProcessingException.class, 
            () -> barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("generateBarcode should throw exception for invalid UPC_A content")
    void testGenerateBarcodeInvalidUPCA() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.UPC_A);
        request.setContent("123"); // UPC_A requires 12 digits
        request.setWidth(300);
        request.setHeight(100);
        
        assertThrows(BarcodeProcessingException.class, 
            () -> barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("generateBarcode should generate UPC_E barcode")
    void testGenerateBarcodeUPCE() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.UPC_E);
        request.setContent("01234565");
        request.setWidth(300);
        request.setHeight(100);
        request.setMargin(10);
        
        String result = barcodeService.generateBarcode(request);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("generateBarcode should generate CODE_39 barcode")
    void testGenerateBarcodeCode39() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.CODE_39);
        request.setContent("ABC123");
        request.setWidth(300);
        request.setHeight(100);
        request.setMargin(10);
        
        String result = barcodeService.generateBarcode(request);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("generateBarcode should generate CODE_93 barcode")
    void testGenerateBarcodeCode93() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.CODE_93);
        request.setContent("TEST93");
        request.setWidth(300);
        request.setHeight(100);
        request.setMargin(10);
        
        String result = barcodeService.generateBarcode(request);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("generateBarcode should generate AZTEC barcode")
    void testGenerateBarcodeAztec() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.AZTEC);
        request.setContent("AZTEC DATA");
        request.setWidth(300);
        request.setHeight(300);
        request.setMargin(10);
        
        String result = barcodeService.generateBarcode(request);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("generateBarcode should generate PDF_417 barcode")
    void testGenerateBarcodePDF417() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.PDF_417);
        request.setContent("PDF417 CONTENT");
        request.setWidth(300);
        request.setHeight(100);
        request.setMargin(10);
        
        String result = barcodeService.generateBarcode(request);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("generateBarcode should generate MAXICODE barcode")
    void testGenerateBarcodeMaxicode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.MAXICODE);
        request.setContent("MAXICODE DATA");
        request.setWidth(300);
        request.setHeight(300);
        request.setMargin(10);
        
        // MAXICODE no está soportado por ZXing encoder
        assertThrows(IllegalArgumentException.class, 
            () -> barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("readBarcodeFromImage should throw exception for invalid image")
    void testReadBarcodeFromImageInvalid() {
        MockMultipartFile invalidFile = new MockMultipartFile(
            "file", "test.png", "image/png", "NOT_AN_IMAGE".getBytes());
        
        assertThrows(BarcodeProcessingException.class, 
            () -> barcodeService.readBarcodeFromImage(invalidFile));
    }
}
