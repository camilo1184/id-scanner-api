package com.api.idscanner.controller;

import com.api.idscanner.dto.*;
import com.api.idscanner.service.BarcodeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Base64;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BarcodeController.class)
@DisplayName("BarcodeController Tests")
class BarcodeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BarcodeService barcodeService;

    @Test
    @DisplayName("POST /v1/barcode/read/image should read barcode from image")
    void testReadBarcodeFromImage() throws Exception {
        BarcodeResponse mockResponse = new BarcodeResponse();
        mockResponse.setRawContent("123456789012");
        mockResponse.setBarcodeType(BarcodeType.EAN_13);
        mockResponse.setBarcodeFormat("EAN_13");
        mockResponse.setTimestamp(LocalDateTime.now());

        when(barcodeService.readBarcodeFromImage(any())).thenReturn(mockResponse);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "barcode.jpg",
                "image/jpeg",
                "barcode image content".getBytes()
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rawContent").value("123456789012"))
                .andExpect(jsonPath("$.barcodeType").value("EAN_13"))
                .andExpect(jsonPath("$.barcodeFormat").value("EAN_13"));
    }

    @Test
    @DisplayName("POST /v1/barcode/read/image should fail with empty file")
    void testReadBarcodeFromImageEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.jpg",
                "image/jpeg",
                new byte[0]
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(emptyFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/read/image should fail with non-image file")
    void testReadBarcodeFromImageNonImageFile() throws Exception {
        MockMultipartFile textFile = new MockMultipartFile(
                "file",
                "document.txt",
                "text/plain",
                "not an image".getBytes()
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(textFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/read/image should handle null content type")
    void testReadBarcodeFromImageNullContentType() throws Exception {
        MockMultipartFile fileWithNullContentType = new MockMultipartFile(
                "file",
                "barcode.jpg",
                null,
                "image content".getBytes()
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(fileWithNullContentType))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/read/url should read barcode from URL")
    void testReadBarcodeFromUrl() throws Exception {
        BarcodeResponse mockResponse = new BarcodeResponse();
        mockResponse.setRawContent("CODE128DATA");
        mockResponse.setBarcodeType(BarcodeType.CODE_128);
        mockResponse.setBarcodeFormat("CODE_128");
        mockResponse.setTimestamp(LocalDateTime.now());

        when(barcodeService.readBarcodeFromUrl(anyString())).thenReturn(mockResponse);

        BarcodeUrlRequest request = new BarcodeUrlRequest("https://example.com/barcode.jpg");

        mockMvc.perform(post("/v1/barcode/read/url")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rawContent").value("CODE128DATA"))
                .andExpect(jsonPath("$.barcodeType").value("CODE_128"));
    }

    @Test
    @DisplayName("POST /v1/barcode/read/base64 should read barcode from base64")
    void testReadBarcodeFromBase64() throws Exception {
        BarcodeResponse mockResponse = new BarcodeResponse();
        mockResponse.setRawContent("QRCODEDATA");
        mockResponse.setBarcodeType(BarcodeType.DATA_MATRIX);
        mockResponse.setBarcodeFormat("DATA_MATRIX");

        when(barcodeService.readBarcodeFromBase64(anyString())).thenReturn(mockResponse);

        BarcodeBase64Request request = new BarcodeBase64Request("iVBORw0KGgoAAAANSUhEUgAAAAUA");

        mockMvc.perform(post("/v1/barcode/read/base64")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rawContent").value("QRCODEDATA"))
                .andExpect(jsonPath("$.barcodeType").value("DATA_MATRIX"));
    }

    @Test
    @DisplayName("POST /v1/barcode/generate should generate barcode")
    void testGenerateBarcode() throws Exception {
        String mockBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAUA";
        when(barcodeService.generateBarcode(any())).thenReturn(mockBase64);

        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("TEST123");
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setWidth(300);
        request.setHeight(100);
        request.setMargin(2);

        mockMvc.perform(post("/v1/barcode/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.barcode").exists())
                .andExpect(jsonPath("$.format").value("PNG"))
                .andExpect(jsonPath("$.barcodeType").value("CODE_128"))
                .andExpect(jsonPath("$.dimensions").value("300x100"));
    }

    @Test
    @DisplayName("GET /v1/barcode/generate/image should generate barcode image")
    void testGenerateBarcodeImage() throws Exception {
        String mockBase64 = Base64.getEncoder().encodeToString("fake image".getBytes());
        when(barcodeService.generateBarcode(any())).thenReturn(mockBase64);

        mockMvc.perform(get("/v1/barcode/generate/image")
                .param("content", "TEST456")
                .param("type", "CODE_128")
                .param("width", "400")
                .param("height", "150"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    @DisplayName("GET /v1/barcode/generate/image should use default parameters")
    void testGenerateBarcodeImageDefaults() throws Exception {
        String mockBase64 = Base64.getEncoder().encodeToString("fake image".getBytes());
        when(barcodeService.generateBarcode(any())).thenReturn(mockBase64);

        mockMvc.perform(get("/v1/barcode/generate/image")
                .param("content", "DEFAULT"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    @DisplayName("GET /v1/barcode/types should return supported barcode types")
    void testGetSupportedTypes() throws Exception {
        mockMvc.perform(get("/v1/barcode/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.1D_barcodes").exists())
                .andExpect(jsonPath("$.2D_barcodes").exists())
                .andExpect(jsonPath("$.feed_barcodes").exists())
                .andExpect(jsonPath("$.1D_barcodes.EAN_13").exists())
                .andExpect(jsonPath("$.1D_barcodes.CODE_128").exists())
                .andExpect(jsonPath("$.2D_barcodes.PDF_417").exists())
                .andExpect(jsonPath("$.2D_barcodes.DATA_MATRIX").exists());
    }

    @Test
    @DisplayName("Should handle service exception in readBarcodeFromImage")
    void testReadBarcodeFromImageServiceException() throws Exception {
        when(barcodeService.readBarcodeFromImage(any()))
                .thenThrow(new RuntimeException("No barcode found"));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "barcode.jpg",
                "image/jpeg",
                "invalid barcode".getBytes()
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(file))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("Should handle service exception in readBarcodeFromUrl")
    void testReadBarcodeFromUrlServiceException() throws Exception {
        when(barcodeService.readBarcodeFromUrl(anyString()))
                .thenThrow(new RuntimeException("Cannot download image"));

        BarcodeUrlRequest request = new BarcodeUrlRequest("https://invalid.com/barcode.jpg");

        mockMvc.perform(post("/v1/barcode/read/url")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("Should handle service exception in generateBarcode")
    void testGenerateBarcodeServiceException() throws Exception {
        when(barcodeService.generateBarcode(any()))
                .thenThrow(new IllegalArgumentException("Invalid content"));

        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("");
        request.setBarcodeType(BarcodeType.EAN_13);

        mockMvc.perform(post("/v1/barcode/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Should read PDF_417 barcode from image")
    void testReadPDF417Barcode() throws Exception {
        BarcodeResponse mockResponse = new BarcodeResponse();
        mockResponse.setRawContent("PDF417_DATA");
        mockResponse.setBarcodeType(BarcodeType.PDF_417);
        mockResponse.setBarcodeFormat("PDF_417");

        when(barcodeService.readBarcodeFromImage(any())).thenReturn(mockResponse);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "pdf417.jpg",
                "image/jpeg",
                "pdf417 barcode".getBytes()
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.barcodeType").value("PDF_417"));
    }

    @Test
    @DisplayName("Should generate EAN_13 barcode")
    void testGenerateEAN13Barcode() throws Exception {
        String mockBase64 = "encoded_ean13_image";
        when(barcodeService.generateBarcode(any())).thenReturn(mockBase64);

        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("5901234123457");
        request.setBarcodeType(BarcodeType.EAN_13);
        request.setWidth(300);
        request.setHeight(100);

        mockMvc.perform(post("/v1/barcode/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.barcodeType").value("EAN_13"));
    }

    @Test
    @DisplayName("Should generate DATA_MATRIX barcode")
    void testGenerateDataMatrixBarcode() throws Exception {
        String mockBase64 = "encoded_datamatrix_image";
        when(barcodeService.generateBarcode(any())).thenReturn(mockBase64);

        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("DATAMATRIX123");
        request.setBarcodeType(BarcodeType.DATA_MATRIX);
        request.setWidth(200);
        request.setHeight(200);

        mockMvc.perform(post("/v1/barcode/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.barcodeType").value("DATA_MATRIX"))
                .andExpect(jsonPath("$.dimensions").value("200x200"));
    }

    @Test
    @DisplayName("Should handle large image file for reading")
    void testReadBarcodeFromLargeImage() throws Exception {
        BarcodeResponse mockResponse = new BarcodeResponse();
        mockResponse.setRawContent("LARGE_IMAGE_BARCODE");
        mockResponse.setBarcodeType(BarcodeType.CODE_128);

        when(barcodeService.readBarcodeFromImage(any())).thenReturn(mockResponse);

        byte[] largeContent = new byte[3 * 1024 * 1024]; // 3MB
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large_barcode.jpg",
                "image/jpeg",
                largeContent
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rawContent").value("LARGE_IMAGE_BARCODE"));
    }

    @Test
    @DisplayName("Should handle PNG image format")
    void testReadBarcodeFromPNG() throws Exception {
        BarcodeResponse mockResponse = new BarcodeResponse();
        mockResponse.setRawContent("PNG_BARCODE");
        mockResponse.setBarcodeType(BarcodeType.CODE_128);

        when(barcodeService.readBarcodeFromImage(any())).thenReturn(mockResponse);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "barcode.png",
                "image/png",
                "png barcode image".getBytes()
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rawContent").value("PNG_BARCODE"));
    }

    @Test
    @DisplayName("Should include all barcode types in supported types response")
    void testGetSupportedTypesComplete() throws Exception {
        mockMvc.perform(get("/v1/barcode/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.1D_barcodes.EAN_13").exists())
                .andExpect(jsonPath("$.1D_barcodes.EAN_8").exists())
                .andExpect(jsonPath("$.1D_barcodes.UPC_A").exists())
                .andExpect(jsonPath("$.1D_barcodes.CODE_39").exists())
                .andExpect(jsonPath("$.1D_barcodes.CODE_93").exists())
                .andExpect(jsonPath("$.1D_barcodes.CODE_128").exists())
                .andExpect(jsonPath("$.2D_barcodes.PDF_417").exists())
                .andExpect(jsonPath("$.2D_barcodes.DATA_MATRIX").exists())
                .andExpect(jsonPath("$.2D_barcodes.AZTEC").exists());
    }
}
