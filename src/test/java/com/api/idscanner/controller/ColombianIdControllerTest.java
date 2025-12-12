package com.api.idscanner.controller;

import com.api.idscanner.dto.BarcodeBase64Request;
import com.api.idscanner.dto.BarcodeUrlRequest;
import com.api.idscanner.dto.ColombianIdResponse;
import com.api.idscanner.service.ColombianIdService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

@WebMvcTest(ColombianIdController.class)
@DisplayName("ColombianIdController Tests")
class ColombianIdControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ColombianIdService colombianIdService;

    @Test
    @DisplayName("POST /v1/colombian-id/extract/image should extract ID from image")
    void testExtractFromImage() throws Exception {
        // Mock response
        ColombianIdResponse mockResponse = ColombianIdResponse.builder()
                .documentNumber("1234567890")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .birthDate(LocalDate.of(1990, 5, 15))
                .bloodType("O+")
                .expeditionDate(LocalDate.of(2010, 3, 20))
                .build();

        when(colombianIdService.extractFromImage(any())).thenReturn(mockResponse);

        // Create mock file
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cedula.jpg",
                "image/jpeg",
                "fake cedula image content".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-id/extract/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentNumber").value("1234567890"))
                .andExpect(jsonPath("$.firstName").value("Juan"))
                .andExpect(jsonPath("$.secondName").value("Carlos"))
                .andExpect(jsonPath("$.firstSurname").value("Pérez"))
                .andExpect(jsonPath("$.secondSurname").value("Gómez"))
                .andExpect(jsonPath("$.bloodType").value("O+"));
    }

    @Test
    @DisplayName("POST /v1/colombian-id/extract/image should fail with empty file")
    void testExtractFromImageEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.jpg",
                "image/jpeg",
                new byte[0]
        );

        mockMvc.perform(multipart("/v1/colombian-id/extract/image")
                .file(emptyFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/colombian-id/extract/image should fail with non-image file")
    void testExtractFromImageNonImageFile() throws Exception {
        MockMultipartFile textFile = new MockMultipartFile(
                "file",
                "document.txt",
                "text/plain",
                "not an image".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-id/extract/image")
                .file(textFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/colombian-id/extract/image should handle null content type")
    void testExtractFromImageNullContentType() throws Exception {
        MockMultipartFile fileWithNullContentType = new MockMultipartFile(
                "file",
                "cedula.jpg",
                null, // null content type
                "image content".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-id/extract/image")
                .file(fileWithNullContentType))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/colombian-id/extract/url should extract ID from URL")
    void testExtractFromUrl() throws Exception {
        ColombianIdResponse mockResponse = ColombianIdResponse.builder()
                .documentNumber("9876543210")
                .firstName("María")
                .firstSurname("García")
                .birthDate(LocalDate.of(1985, 8, 22))
                .bloodType("A+")
                .build();

        when(colombianIdService.extractFromUrl(anyString())).thenReturn(mockResponse);

        BarcodeUrlRequest request = new BarcodeUrlRequest("https://example.com/cedula.jpg");

        mockMvc.perform(post("/v1/colombian-id/extract/url")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentNumber").value("9876543210"))
                .andExpect(jsonPath("$.firstName").value("María"))
                .andExpect(jsonPath("$.firstSurname").value("García"))
                .andExpect(jsonPath("$.bloodType").value("A+"));
    }

    @Test
    @DisplayName("POST /v1/colombian-id/extract/base64 should extract ID from base64")
    void testExtractFromBase64() throws Exception {
        ColombianIdResponse mockResponse = ColombianIdResponse.builder()
                .documentNumber("1122334455")
                .firstName("Pedro")
                .firstSurname("Rodríguez")
                .birthDate(LocalDate.of(1992, 11, 10))
                .bloodType("B+")
                .expeditionDate(LocalDate.of(2015, 6, 5))
                .build();

        when(colombianIdService.extractFromBase64(anyString())).thenReturn(mockResponse);

        BarcodeBase64Request request = new BarcodeBase64Request("iVBORw0KGgoAAAANSUhEUgAAAAUA");

        mockMvc.perform(post("/v1/colombian-id/extract/base64")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentNumber").value("1122334455"))
                .andExpect(jsonPath("$.firstName").value("Pedro"))
                .andExpect(jsonPath("$.bloodType").value("B+"));
    }

    @Test
    @DisplayName("POST /v1/colombian-id/parse should parse raw content")
    void testParseRawContent() throws Exception {
        ColombianIdResponse mockResponse = ColombianIdResponse.builder()
                .documentNumber("5544332211")
                .firstName("Ana")
                .secondName("Lucía")
                .firstSurname("Martínez")
                .secondSurname("López")
                .birthDate(LocalDate.of(1988, 3, 14))
                .bloodType("AB+")
                .build();

        when(colombianIdService.parseRawContent(anyString())).thenReturn(mockResponse);

        ColombianIdController.RawContentRequest request = 
                new ColombianIdController.RawContentRequest("RAW_PDF417_CONTENT_DATA");

        mockMvc.perform(post("/v1/colombian-id/parse")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentNumber").value("5544332211"))
                .andExpect(jsonPath("$.firstName").value("Ana"))
                .andExpect(jsonPath("$.secondName").value("Lucía"))
                .andExpect(jsonPath("$.firstSurname").value("Martínez"))
                .andExpect(jsonPath("$.secondSurname").value("López"));
    }

    @Test
    @DisplayName("POST /v1/colombian-id/parse should fail with empty content")
    void testParseRawContentEmpty() throws Exception {
        ColombianIdController.RawContentRequest request = 
                new ColombianIdController.RawContentRequest("");

        mockMvc.perform(post("/v1/colombian-id/parse")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /v1/colombian-id/parse should fail with null content")
    void testParseRawContentNull() throws Exception {
        ColombianIdController.RawContentRequest request = 
                new ColombianIdController.RawContentRequest(null);

        mockMvc.perform(post("/v1/colombian-id/parse")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle service exception in extractFromImage")
    void testExtractFromImageServiceException() throws Exception {
        when(colombianIdService.extractFromImage(any()))
                .thenThrow(new RuntimeException("PDF417 barcode not found"));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cedula.jpg",
                "image/jpeg",
                "invalid cedula content".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-id/extract/image")
                .file(file))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("Should handle service exception in extractFromUrl")
    void testExtractFromUrlServiceException() throws Exception {
        when(colombianIdService.extractFromUrl(anyString()))
                .thenThrow(new RuntimeException("Cannot download image"));

        BarcodeUrlRequest request = new BarcodeUrlRequest("https://invalid.com/cedula.jpg");

        mockMvc.perform(post("/v1/colombian-id/extract/url")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("Should handle service exception in extractFromBase64")
    void testExtractFromBase64ServiceException() throws Exception {
        when(colombianIdService.extractFromBase64(anyString()))
                .thenThrow(new RuntimeException("Invalid base64 format"));

        BarcodeBase64Request request = new BarcodeBase64Request("INVALID_BASE64!!!");

        mockMvc.perform(post("/v1/colombian-id/extract/base64")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("Should extract complete ID information with all fields")
    void testExtractCompleteIdInformation() throws Exception {
        ColombianIdResponse mockResponse = ColombianIdResponse.builder()
                .documentNumber("1234567890")
                .firstName("Carlos")
                .secondName("Andrés")
                .firstSurname("Ramírez")
                .secondSurname("Sánchez")
                .birthDate(LocalDate.of(1995, 7, 20))
                .bloodType("O-")
                .expeditionDate(LocalDate.of(2013, 9, 15))
                .build();

        when(colombianIdService.extractFromImage(any())).thenReturn(mockResponse);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cedula_complete.jpg",
                "image/jpeg",
                "complete cedula data".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-id/extract/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentNumber").value("1234567890"))
                .andExpect(jsonPath("$.firstName").value("Carlos"))
                .andExpect(jsonPath("$.secondName").value("Andrés"))
                .andExpect(jsonPath("$.firstSurname").value("Ramírez"))
                .andExpect(jsonPath("$.secondSurname").value("Sánchez"))
                .andExpect(jsonPath("$.bloodType").value("O-"))
                .andExpect(jsonPath("$.birthDate").exists())
                .andExpect(jsonPath("$.expeditionDate").exists());
    }

    @Test
    @DisplayName("Should handle large image file upload")
    void testExtractFromImageLargeFile() throws Exception {
        ColombianIdResponse mockResponse = ColombianIdResponse.builder()
                .documentNumber("1111111111")
                .firstName("Luis")
                .firstSurname("González")
                .build();

        when(colombianIdService.extractFromImage(any())).thenReturn(mockResponse);

        byte[] largeContent = new byte[2 * 1024 * 1024]; // 2MB
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large_cedula.jpg",
                "image/jpeg",
                largeContent
        );

        mockMvc.perform(multipart("/v1/colombian-id/extract/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentNumber").value("1111111111"));
    }

    @Test
    @DisplayName("Should handle PNG image format")
    void testExtractFromImagePNG() throws Exception {
        ColombianIdResponse mockResponse = ColombianIdResponse.builder()
                .documentNumber("2222222222")
                .firstName("Diana")
                .firstSurname("Torres")
                .build();

        when(colombianIdService.extractFromImage(any())).thenReturn(mockResponse);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cedula.png",
                "image/png",
                "png image content".getBytes()
        );

        mockMvc.perform(multipart("/v1/colombian-id/extract/image")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentNumber").value("2222222222"));
    }

    @Test
    @DisplayName("RawContentRequest should be created with content")
    void testRawContentRequestCreation() {
        ColombianIdController.RawContentRequest request = 
                new ColombianIdController.RawContentRequest("TEST_RAW_CONTENT");
        
        assertEquals("TEST_RAW_CONTENT", request.rawContent());
    }
}
