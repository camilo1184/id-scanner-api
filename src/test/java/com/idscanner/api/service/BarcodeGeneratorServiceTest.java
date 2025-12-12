package com.idscanner.api.service;

import com.google.zxing.BarcodeFormat;
import com.idscanner.api.exception.BarcodeProcessingException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BarcodeGeneratorServiceTest {

    @Autowired
    private BarcodeGeneratorService barcodeGeneratorService;

    @Test
    void testGenerateQRCode() {
        String content = "https://example.com";
        String result = barcodeGeneratorService.generateBarcode(content, "QR_CODE", 300, 300);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void testGenerateCode128() {
        String content = "123456789";
        String result = barcodeGeneratorService.generateBarcode(content, "CODE_128", 300, 100);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void testGenerateBarcodeWithEmptyContent() {
        assertThrows(BarcodeProcessingException.class, () -> {
            barcodeGeneratorService.generateBarcode("", "QR_CODE", 300, 300);
        });
    }

    @Test
    void testGenerateBarcodeWithNullContent() {
        assertThrows(BarcodeProcessingException.class, () -> {
            barcodeGeneratorService.generateBarcode(null, "QR_CODE", 300, 300);
        });
    }

    @Test
    void testGenerateBarcodeWithDefaultDimensions() {
        String content = "Test content";
        String result = barcodeGeneratorService.generateBarcode(content, "QR_CODE", null, null);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }
}
