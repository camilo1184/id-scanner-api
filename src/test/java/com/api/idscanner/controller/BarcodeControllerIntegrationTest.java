package com.api.idscanner.controller;

import com.api.idscanner.dto.BarcodeGenerateRequest;
import com.api.idscanner.dto.BarcodeType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("BarcodeController Integration Tests")
class BarcodeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /v1/barcode/generate should generate barcode successfully")
    void testGenerateBarcodeSuccess() throws Exception {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setContent("TEST123");
        request.setWidth(300);
        request.setHeight(100);
        request.setMargin(10);

        mockMvc.perform(post("/v1/barcode/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.barcode").exists())
                .andExpect(jsonPath("$.barcodeType").value("CODE_128"))
                .andExpect(jsonPath("$.format").value("PNG"));
    }

    @Test
    @DisplayName("POST /v1/barcode/generate should fail with empty content")
    void testGenerateBarcodeEmptyContent() throws Exception {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.CODE_128);
        request.setContent("");
        request.setWidth(300);
        request.setHeight(100);

        mockMvc.perform(post("/v1/barcode/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/generate should fail with invalid EAN_13 length")
    void testGenerateBarcodeInvalidEAN13() throws Exception {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setBarcodeType(BarcodeType.EAN_13);
        request.setContent("123");
        request.setWidth(300);
        request.setHeight(100);

        mockMvc.perform(post("/v1/barcode/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/read/image should fail with empty file")
    void testReadBarcodeEmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.png",
                "image/png",
                new byte[0]
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/read/image should fail with non-image file")
    void testReadBarcodeNonImageFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Not an image".getBytes()
        );

        mockMvc.perform(multipart("/v1/barcode/read/image")
                .file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/read/url should fail with invalid URL")
    void testReadBarcodeInvalidUrl() throws Exception {
        String requestBody = "{\"imageUrl\": \"not-a-valid-url\"}";

        mockMvc.perform(post("/v1/barcode/read/url")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/read/base64 should fail with invalid base64")
    void testReadBarcodeInvalidBase64() throws Exception {
        String requestBody = "{\"base64Image\": \"invalid_base64_!!!\"}";

        mockMvc.perform(post("/v1/barcode/read/base64")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/read/url should validate empty URL")
    void testReadBarcodeEmptyUrl() throws Exception {
        String requestBody = "{\"imageUrl\": \"\"}";

        mockMvc.perform(post("/v1/barcode/read/url")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/barcode/read/base64 should validate empty base64")
    void testReadBarcodeEmptyBase64() throws Exception {
        String requestBody = "{\"base64Image\": \"\"}";

        mockMvc.perform(post("/v1/barcode/read/base64")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
