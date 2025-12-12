package com.idscanner.api.controller;

import com.idscanner.api.dto.BarcodeGenerateRequest;
import com.idscanner.api.service.BarcodeGeneratorService;
import com.idscanner.api.service.BarcodeReaderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BarcodeController.class)
class BarcodeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BarcodeReaderService barcodeReaderService;

    @MockBean
    private BarcodeGeneratorService barcodeGeneratorService;

    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/barcode/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Barcode service is running"));
    }

    @Test
    void testGenerateBarcodeEndpoint() throws Exception {
        String mockBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==";
        when(barcodeGeneratorService.generateBarcode(anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(mockBase64);

        String requestJson = """
                {
                    "content": "https://example.com",
                    "format": "QR_CODE",
                    "width": 300,
                    "height": 300
                }
                """;

        mockMvc.perform(post("/barcode/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.format").value("QR_CODE"))
                .andExpect(jsonPath("$.text").value("https://example.com"))
                .andExpect(jsonPath("$.imageBase64").value(mockBase64));
    }
}
