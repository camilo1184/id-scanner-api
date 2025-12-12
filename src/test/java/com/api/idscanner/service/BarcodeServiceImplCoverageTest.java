package com.api.idscanner.service;

import com.api.idscanner.dto.BarcodeGenerateRequest;
import com.api.idscanner.dto.BarcodeResponse;
import com.api.idscanner.dto.BarcodeType;
import com.api.idscanner.exception.BarcodeProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Additional tests for BarcodeServiceImpl to achieve higher coverage.
 * Targets: getEAN13Country, getEAN8Country, generateBarcode, mapFromZxingFormat
 */
@DisplayName("BarcodeServiceImpl Extended Coverage Tests")
class BarcodeServiceImplCoverageTest {

    private BarcodeServiceImpl barcodeService;

    @BeforeEach
    void setUp() {
        barcodeService = new BarcodeServiceImpl();
    }

    // ============ Generate Barcode Tests - Various Types ============

    @Test
    @DisplayName("Should generate EAN-13 barcode")
    void testGenerateEan13Barcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("5901234123457");
        request.setBarcodeType(BarcodeType.EAN_13);
        request.setWidth(300);
        request.setHeight(150);
        request.setMargin(2);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("Should generate EAN-8 barcode")
    void testGenerateEan8Barcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("12345670");
        request.setBarcodeType(BarcodeType.EAN_8);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate UPC-A barcode")
    void testGenerateUpcABarcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("012345678905");
        request.setBarcodeType(BarcodeType.UPC_A);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate UPC-E barcode")
    void testGenerateUpcEBarcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("01234565");
        request.setBarcodeType(BarcodeType.UPC_E);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate CODE-39 barcode")
    void testGenerateCode39Barcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("CODE39TEST");
        request.setBarcodeType(BarcodeType.CODE_39);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate CODE-93 barcode")
    void testGenerateCode93Barcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("CODE93TEST");
        request.setBarcodeType(BarcodeType.CODE_93);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate CODE-128 barcode")
    void testGenerateCode128Barcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("Code128Test!");
        request.setBarcodeType(BarcodeType.CODE_128);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate CODABAR barcode")
    void testGenerateCodabarBarcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("A123456789B");
        request.setBarcodeType(BarcodeType.CODABAR);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate ITF barcode")
    void testGenerateItfBarcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("1234567890");
        request.setBarcodeType(BarcodeType.ITF);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate DATA_MATRIX barcode")
    void testGenerateDataMatrixBarcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("DataMatrixContent");
        request.setBarcodeType(BarcodeType.DATA_MATRIX);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate AZTEC barcode")
    void testGenerateAztecBarcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("AztecContent");
        request.setBarcodeType(BarcodeType.AZTEC);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate PDF-417 barcode")
    void testGeneratePdf417Barcode() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("PDF417 Content Test");
        request.setBarcodeType(BarcodeType.PDF_417);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    // Note: MAXICODE, RSS_14, RSS_EXPANDED don't have encoders available in ZXing

    // ============ Validation Error Tests ============

    @Test
    @DisplayName("Should throw exception for invalid EAN-13 content")
    void testInvalidEan13Content() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("12345");  // Invalid - must be 13 digits
        request.setBarcodeType(BarcodeType.EAN_13);

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("Should throw exception for invalid EAN-8 content")
    void testInvalidEan8Content() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("123");  // Invalid - must be 8 digits
        request.setBarcodeType(BarcodeType.EAN_8);

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("Should throw exception for invalid UPC-A content")
    void testInvalidUpcAContent() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("12345");  // Invalid - must be 12 digits
        request.setBarcodeType(BarcodeType.UPC_A);

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("Should throw exception for invalid UPC-E content")
    void testInvalidUpcEContent() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("123");  // Invalid - must be 8 digits
        request.setBarcodeType(BarcodeType.UPC_E);

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("Should throw exception for invalid ITF content - odd digits")
    void testInvalidItfContentOddDigits() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("123");  // Invalid - must be even number of digits
        request.setBarcodeType(BarcodeType.ITF);

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("Should throw exception for invalid ITF content - non-numeric")
    void testInvalidItfContentNonNumeric() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("12AB");  // Invalid - must be numeric
        request.setBarcodeType(BarcodeType.ITF);

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.generateBarcode(request));
    }

    @Test
    @DisplayName("Should throw exception for EAN-13 with non-numeric content")
    void testEan13NonNumeric() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("123456789012A");  // Invalid - contains letter
        request.setBarcodeType(BarcodeType.EAN_13);

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.generateBarcode(request));
    }

    // ============ Read from Base64 Tests ============

    @Test
    @DisplayName("Should throw exception for invalid base64")
    void testReadInvalidBase64() {
        String invalidBase64 = "not-valid-base64!!!";
        
        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.readBarcodeFromBase64(invalidBase64));
    }

    @Test
    @DisplayName("Should throw exception for empty base64")
    void testReadEmptyBase64() {
        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.readBarcodeFromBase64(""));
    }

    // ============ Custom Dimensions Tests ============

    @Test
    @DisplayName("Should generate barcode with custom width and height")
    void testGenerateBarcodeCustomDimensions() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("CustomSize123");
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setWidth(500);
        request.setHeight(200);
        request.setMargin(10);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should generate barcode with zero margin")
    void testGenerateBarcodeZeroMargin() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("ZeroMargin");
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setMargin(0);

        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    // ============ Unknown Barcode Type Tests ============

    @Test
    @DisplayName("Should handle UNKNOWN barcode type")
    void testGenerateUnknownBarcodeType() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("UnknownType");
        request.setBarcodeType(BarcodeType.UNKNOWN);

        // Should fall back to CODE_128
        String result = barcodeService.generateBarcode(request);
        assertNotNull(result);
    }

    // ============ Read from URL Tests ============

    @Test
    @DisplayName("Should throw exception for invalid URL")
    void testReadFromInvalidUrl() {
        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.readBarcodeFromUrl("not-a-url"));
    }

    @Test
    @DisplayName("Should throw exception for non-existent URL")
    void testReadFromNonExistentUrl() {
        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.readBarcodeFromUrl("http://non-existent-domain-12345.com/barcode.png"));
    }

    // ============ Read from Image Tests ============

    @Test
    @DisplayName("Should throw exception for invalid image file")
    void testReadFromInvalidImage() {
        MockMultipartFile invalidFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "This is not an image".getBytes()
        );

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.readBarcodeFromImage(invalidFile));
    }

    @Test
    @DisplayName("Should throw exception for empty image file")
    void testReadFromEmptyImage() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.png",
                "image/png",
                new byte[0]
        );

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.readBarcodeFromImage(emptyFile));
    }

    @Test
    @DisplayName("Should throw exception for image without barcode")
    void testReadFromImageWithoutBarcode() throws IOException {
        // Create a simple blank image
        BufferedImage blankImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(blankImage, "png", baos);
        
        MockMultipartFile imageFile = new MockMultipartFile(
                "file",
                "blank.png",
                "image/png",
                baos.toByteArray()
        );

        assertThrows(BarcodeProcessingException.class, () -> 
            barcodeService.readBarcodeFromImage(imageFile));
    }

    // ============ Generate and Read Roundtrip Tests ============

    @Test
    @DisplayName("Should generate and read back EAN-13")
    void testGenerateAndReadEan13Roundtrip() {
        String content = "5901234123457";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.EAN_13);
        request.setWidth(400);
        request.setHeight(200);
        request.setMargin(10);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        assertEquals(content, response.getRawContent());
        assertEquals(BarcodeType.EAN_13, response.getBarcodeType());
    }

    @Test
    @DisplayName("Should generate and read back CODE-128")
    void testGenerateAndReadCode128Roundtrip() {
        String content = "TestCode128";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setWidth(400);
        request.setHeight(200);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        assertEquals(content, response.getRawContent());
    }

    @Test
    @DisplayName("Should generate and read back PDF-417")
    void testGenerateAndReadPdf417Roundtrip() {
        String content = "PDF417 Test Content";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.PDF_417);
        request.setWidth(400);
        request.setHeight(200);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        assertEquals(content, response.getRawContent());
    }

    @Test
    @DisplayName("Should generate and read back EAN-8")
    void testGenerateAndReadEan8Roundtrip() {
        String content = "12345670";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.EAN_8);
        request.setWidth(300);
        request.setHeight(150);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        assertEquals(content, response.getRawContent());
    }

    @Test
    @DisplayName("Should generate and read back DATA_MATRIX")
    void testGenerateAndReadDataMatrixRoundtrip() {
        String content = "DataMatrix123";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.DATA_MATRIX);
        request.setWidth(300);
        request.setHeight(300);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        assertEquals(content, response.getRawContent());
    }

    @Test
    @DisplayName("Should generate and read back AZTEC")
    void testGenerateAndReadAztecRoundtrip() {
        String content = "AztecCode123";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.AZTEC);
        request.setWidth(300);
        request.setHeight(300);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        assertEquals(content, response.getRawContent());
    }

    @Test
    @DisplayName("Should generate and read back CODE-39")
    void testGenerateAndReadCode39Roundtrip() {
        String content = "CODE39";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.CODE_39);
        request.setWidth(400);
        request.setHeight(200);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        assertEquals(content, response.getRawContent());
    }

    @Test
    @DisplayName("Should generate and read back ITF")
    void testGenerateAndReadItfRoundtrip() {
        String content = "1234567890";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.ITF);
        request.setWidth(400);
        request.setHeight(200);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        assertEquals(content, response.getRawContent());
    }

    @Test
    @DisplayName("Should generate and read back CODABAR")
    void testGenerateAndReadCodabarRoundtrip() {
        String content = "A12345B";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.CODABAR);
        request.setWidth(400);
        request.setHeight(200);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        // CODABAR strips start/stop characters when reading
        assertTrue(response.getRawContent().contains("12345"));
    }

    @Test
    @DisplayName("Should generate and read back CODE-93")
    void testGenerateAndReadCode93Roundtrip() {
        String content = "CODE93";
        
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent(content);
        request.setBarcodeType(BarcodeType.CODE_93);
        request.setWidth(400);
        request.setHeight(200);

        String base64 = barcodeService.generateBarcode(request);
        BarcodeResponse response = barcodeService.readBarcodeFromBase64(base64);

        assertNotNull(response);
        assertEquals(content, response.getRawContent());
    }
}
