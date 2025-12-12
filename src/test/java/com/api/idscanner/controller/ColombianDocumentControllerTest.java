package com.api.idscanner.controller;

import com.api.idscanner.dto.BarcodeBase64Request;
import com.api.idscanner.dto.BarcodeUrlRequest;
import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import com.api.idscanner.service.ColombianDocumentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@WebMvcTest(ColombianDocumentController.class)
@DisplayName("ColombianDocumentController Tests")
class ColombianDocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ColombianDocumentService colombianDocumentService;

    @Test
    @DisplayName("POST /v1/colombian-document/extract/image should extract document from image")
    void testExtractFromImage() throws Exception {
        // Mock response
        ColombianDocumentResponse mockResponse = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentTypeDescription("Cédula de Ciudadanía")
                .documentNumber("1234567890")
                .firstName("Juan")
                .firstSurname("Pérez")
                .birthDate(LocalDate.of(1990, 1, 1))
                .build();

        when(colombianDocumentService.extractFromImage(any())).thenReturn(mockResponse);

        // Create mock file
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cedula.jpg",
                "image/jpeg",
                "fake image content".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-document/extract/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentType").value("CEDULA_CIUDADANIA"))
                .andExpect(jsonPath("$.documentNumber").value("1234567890"))
                .andExpect(jsonPath("$.firstName").value("Juan"))
                .andExpect(jsonPath("$.firstSurname").value("Pérez"));
    }

    @Test
    @DisplayName("POST /v1/colombian-document/extract/image should fail with empty file")
    void testExtractFromImageEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.jpg",
                "image/jpeg",
                new byte[0]
        );

        mockMvc.perform(multipart("/v1/colombian-document/extract/image")
                .file(emptyFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/colombian-document/extract/image should fail with non-image file")
    void testExtractFromImageNonImageFile() throws Exception {
        MockMultipartFile textFile = new MockMultipartFile(
                "file",
                "document.txt",
                "text/plain",
                "not an image".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-document/extract/image")
                .file(textFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/colombian-document/extract/url should extract document from URL")
    void testExtractFromUrl() throws Exception {
        ColombianDocumentResponse mockResponse = ColombianDocumentResponse.builder()
                .documentType(DocumentType.LICENCIA_CONDUCCION)
                .documentTypeDescription("Licencia de Conducción")
                .documentNumber("98765432")
                .firstName("María")
                .firstSurname("García")
                .build();

        when(colombianDocumentService.extractFromUrl(anyString())).thenReturn(mockResponse);

        BarcodeUrlRequest request = new BarcodeUrlRequest("https://example.com/licencia.jpg");

        mockMvc.perform(post("/v1/colombian-document/extract/url")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentType").value("LICENCIA_CONDUCCION"))
                .andExpect(jsonPath("$.documentNumber").value("98765432"))
                .andExpect(jsonPath("$.firstName").value("María"));
    }

    @Test
    @DisplayName("POST /v1/colombian-document/extract/base64 should extract document from base64")
    void testExtractFromBase64() throws Exception {
        ColombianDocumentResponse mockResponse = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_EXTRANJERIA)
                .documentTypeDescription("Cédula de Extranjería")
                .documentNumber("123456789")
                .firstName("Carlos")
                .firstSurname("Rodríguez")
                .nationality("Venezolana")
                .build();

        when(colombianDocumentService.extractFromBase64(anyString())).thenReturn(mockResponse);

        BarcodeBase64Request request = new BarcodeBase64Request("iVBORw0KGgoAAAANSUhEUgAAAAUA");

        mockMvc.perform(post("/v1/colombian-document/extract/base64")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentType").value("CEDULA_EXTRANJERIA"))
                .andExpect(jsonPath("$.documentNumber").value("123456789"))
                .andExpect(jsonPath("$.nationality").value("Venezolana"));
    }

    @Test
    @DisplayName("POST /v1/colombian-document/parse should parse raw content")
    void testParseRawContent() throws Exception {
        ColombianDocumentResponse mockResponse = ColombianDocumentResponse.builder()
                .documentType(DocumentType.TARJETA_IDENTIDAD)
                .documentTypeDescription("Tarjeta de Identidad")
                .documentNumber("1098765432")
                .firstName("Ana")
                .firstSurname("Martínez")
                .build();

        when(colombianDocumentService.parseRawContent(anyString())).thenReturn(mockResponse);

        ColombianDocumentController.RawContentRequest request = 
                new ColombianDocumentController.RawContentRequest("RAW_CONTENT_DATA");

        mockMvc.perform(post("/v1/colombian-document/parse")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentType").value("TARJETA_IDENTIDAD"))
                .andExpect(jsonPath("$.documentNumber").value("1098765432"))
                .andExpect(jsonPath("$.firstName").value("Ana"));
    }

    @Test
    @DisplayName("POST /v1/colombian-document/parse should fail with empty content")
    void testParseRawContentEmpty() throws Exception {
        ColombianDocumentController.RawContentRequest request = 
                new ColombianDocumentController.RawContentRequest("");

        mockMvc.perform(post("/v1/colombian-document/parse")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/colombian-document/parse should fail with null content")
    void testParseRawContentNull() throws Exception {
        ColombianDocumentController.RawContentRequest request = 
                new ColombianDocumentController.RawContentRequest(null);

        mockMvc.perform(post("/v1/colombian-document/parse")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /v1/colombian-document/types should return supported document types")
    void testGetSupportedDocumentTypes() throws Exception {
        mockMvc.perform(get("/v1/colombian-document/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supportedDocuments").isArray())
                .andExpect(jsonPath("$.totalSupported").isNumber())
                .andExpect(jsonPath("$.barcodeFormat").value("PDF417"))
                .andExpect(jsonPath("$.note").exists());
    }

    @Test
    @DisplayName("GET /v1/colombian-document/types should not include UNKNOWN type")
    void testGetSupportedDocumentTypesExcludesUnknown() throws Exception {
        mockMvc.perform(get("/v1/colombian-document/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supportedDocuments[?(@.name=='UNKNOWN')]").doesNotExist());
    }

    @Test
    @DisplayName("GET /v1/colombian-document/types should include document details")
    void testGetSupportedDocumentTypesIncludesDetails() throws Exception {
        mockMvc.perform(get("/v1/colombian-document/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supportedDocuments[0].code").exists())
                .andExpect(jsonPath("$.supportedDocuments[0].name").exists())
                .andExpect(jsonPath("$.supportedDocuments[0].description").exists());
    }

    @Test
    @DisplayName("Should handle service exception in extractFromImage")
    void testExtractFromImageServiceException() throws Exception {
        when(colombianDocumentService.extractFromImage(any()))
                .thenThrow(new RuntimeException("Service error"));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cedula.jpg",
                "image/jpeg",
                "fake image content".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-document/extract/image")
                .file(file))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("Should handle service exception in extractFromUrl")
    void testExtractFromUrlServiceException() throws Exception {
        when(colombianDocumentService.extractFromUrl(anyString()))
                .thenThrow(new RuntimeException("Invalid URL"));

        BarcodeUrlRequest request = new BarcodeUrlRequest("https://invalid.com/image.jpg");

        mockMvc.perform(post("/v1/colombian-document/extract/url")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("Should extract PASAPORTE from image")
    void testExtractPasaporteFromImage() throws Exception {
        ColombianDocumentResponse mockResponse = ColombianDocumentResponse.builder()
                .documentType(DocumentType.PASAPORTE)
                .documentTypeDescription("Pasaporte")
                .documentNumber("PA1234567")
                .firstName("Pedro")
                .firstSurname("López")
                .nationality("Colombiana")
                .build();

        when(colombianDocumentService.extractFromImage(any())).thenReturn(mockResponse);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "pasaporte.jpg",
                "image/jpeg",
                "passport image".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-document/extract/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentType").value("PASAPORTE"))
                .andExpect(jsonPath("$.documentNumber").value("PA1234567"));
    }

    @Test
    @DisplayName("Should handle large file upload")
    void testExtractFromImageLargeFile() throws Exception {
        ColombianDocumentResponse mockResponse = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("1234567890")
                .build();

        when(colombianDocumentService.extractFromImage(any())).thenReturn(mockResponse);

        byte[] largeContent = new byte[1024 * 1024]; // 1MB
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large_cedula.jpg",
                "image/jpeg",
                largeContent
        );

        mockMvc.perform(multipart("/v1/colombian-document/extract/image")
                .file(file))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("RawContentRequest should be created with content")
    void testRawContentRequestCreation() {
        ColombianDocumentController.RawContentRequest request = 
                new ColombianDocumentController.RawContentRequest("TEST_CONTENT");
        
        assertEquals("TEST_CONTENT", request.rawContent());
    }
}
