package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for DTO classes to achieve high code coverage.
 */
@DisplayName("DTO Coverage Tests")
class DtoCoverageTest {

    // ============ DocumentType enum tests ============

    @Test
    @DisplayName("Should test all DocumentType values")
    void testAllDocumentTypeValues() {
        DocumentType[] types = DocumentType.values();
        assertTrue(types.length > 0);
        
        for (DocumentType type : types) {
            assertNotNull(type.getCode());
            assertNotNull(type.getDescription());
        }
    }

    @Test
    @DisplayName("Should get DocumentType by code - all codes")
    void testFromCodeAllValues() {
        assertEquals(DocumentType.CEDULA_CIUDADANIA, DocumentType.fromCode("CC"));
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, DocumentType.fromCode("CE"));
        assertEquals(DocumentType.TARJETA_IDENTIDAD, DocumentType.fromCode("TI"));
        assertEquals(DocumentType.PASAPORTE, DocumentType.fromCode("PA"));
        assertEquals(DocumentType.REGISTRO_CIVIL, DocumentType.fromCode("RC"));
        assertEquals(DocumentType.NIT, DocumentType.fromCode("NIT"));
        assertEquals(DocumentType.LICENCIA_CONDUCCION, DocumentType.fromCode("LIC"));
        assertEquals(DocumentType.TARJETA_PROFESIONAL, DocumentType.fromCode("TP"));
        assertEquals(DocumentType.CARNET_DIPLOMATICO, DocumentType.fromCode("CD"));
        assertEquals(DocumentType.SALVOCONDUCTO, DocumentType.fromCode("SC"));
        assertEquals(DocumentType.PERMISO_ESPECIAL, DocumentType.fromCode("PEP"));
        assertEquals(DocumentType.UNKNOWN, DocumentType.fromCode("UNK"));
    }

    @Test
    @DisplayName("Should get DocumentType by code - case insensitive")
    void testFromCodeCaseInsensitive() {
        assertEquals(DocumentType.CEDULA_CIUDADANIA, DocumentType.fromCode("cc"));
        assertEquals(DocumentType.CEDULA_CIUDADANIA, DocumentType.fromCode("Cc"));
    }

    @Test
    @DisplayName("Should return UNKNOWN for invalid code")
    void testFromCodeInvalidReturnsUnknown() {
        assertEquals(DocumentType.UNKNOWN, DocumentType.fromCode("INVALID"));
        assertEquals(DocumentType.UNKNOWN, DocumentType.fromCode("XYZ"));
        assertEquals(DocumentType.UNKNOWN, DocumentType.fromCode(""));
    }

    @Test
    @DisplayName("Should verify valueOf for all DocumentType constants")
    void testValueOfAllDocumentTypes() {
        assertEquals(DocumentType.CEDULA_CIUDADANIA, DocumentType.valueOf("CEDULA_CIUDADANIA"));
        assertEquals(DocumentType.CEDULA_EXTRANJERIA, DocumentType.valueOf("CEDULA_EXTRANJERIA"));
        assertEquals(DocumentType.TARJETA_IDENTIDAD, DocumentType.valueOf("TARJETA_IDENTIDAD"));
        assertEquals(DocumentType.LICENCIA_CONDUCCION, DocumentType.valueOf("LICENCIA_CONDUCCION"));
        assertEquals(DocumentType.PASAPORTE, DocumentType.valueOf("PASAPORTE"));
        assertEquals(DocumentType.REGISTRO_CIVIL, DocumentType.valueOf("REGISTRO_CIVIL"));
        assertEquals(DocumentType.NIT, DocumentType.valueOf("NIT"));
        assertEquals(DocumentType.TARJETA_PROFESIONAL, DocumentType.valueOf("TARJETA_PROFESIONAL"));
        assertEquals(DocumentType.CARNET_DIPLOMATICO, DocumentType.valueOf("CARNET_DIPLOMATICO"));
        assertEquals(DocumentType.SALVOCONDUCTO, DocumentType.valueOf("SALVOCONDUCTO"));
        assertEquals(DocumentType.PERMISO_ESPECIAL, DocumentType.valueOf("PERMISO_ESPECIAL"));
        assertEquals(DocumentType.UNKNOWN, DocumentType.valueOf("UNKNOWN"));
    }

    // ============ BarcodeType enum tests ============

    @Test
    @DisplayName("Should test all BarcodeType values")
    void testAllBarcodeTypeValues() {
        BarcodeType[] types = BarcodeType.values();
        assertTrue(types.length > 0);
        
        for (BarcodeType type : types) {
            assertNotNull(type.name());
        }
    }

    @Test
    @DisplayName("Should verify valueOf for BarcodeType")
    void testBarcodeTypeValueOf() {
        assertEquals(BarcodeType.EAN_13, BarcodeType.valueOf("EAN_13"));
        assertEquals(BarcodeType.EAN_8, BarcodeType.valueOf("EAN_8"));
        assertEquals(BarcodeType.PDF_417, BarcodeType.valueOf("PDF_417"));
        assertEquals(BarcodeType.DATA_MATRIX, BarcodeType.valueOf("DATA_MATRIX"));
        assertEquals(BarcodeType.CODE_128, BarcodeType.valueOf("CODE_128"));
        assertEquals(BarcodeType.AZTEC, BarcodeType.valueOf("AZTEC"));
        assertEquals(BarcodeType.UNKNOWN, BarcodeType.valueOf("UNKNOWN"));
    }

    // ============ ColombianDocumentResponse tests ============

    @Test
    @DisplayName("Should build ColombianDocumentResponse with all fields")
    void testColombianDocumentResponseAllFields() {
        Map<String, Object> additionalData = new HashMap<>();
        additionalData.put("key1", "value1");
        additionalData.put("key2", 123);

        ColombianDocumentResponse.LicenseInfo licenseInfo = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(LocalDate.of(2030, 12, 31))
                .restrictions("None")
                .serviceType("Particular")
                .transitAuthority("SECRETARIA DE TRANSITO")
                .build();

        ColombianDocumentResponse.ForeignerInfo foreignerInfo = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Venezuela")
                .visaType("Work")
                .entryDate(LocalDate.of(2020, 1, 15))
                .migrationType("Regular")
                .build();

        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentTypeDescription("Cédula de Ciudadanía")
                .documentNumber("1234567890")
                .firstName("JUAN")
                .secondName("CARLOS")
                .firstSurname("GOMEZ")
                .secondSurname("RODRIGUEZ")
                .fullName("JUAN CARLOS GOMEZ RODRIGUEZ")
                .gender("M")
                .genderDescription("Masculino")
                .birthDate(LocalDate.of(1990, 5, 15))
                .birthPlace("Bogotá")
                .nationality("Colombiano")
                .bloodType("O+")
                .fingerprint("ABC123")
                .expeditionDate(LocalDate.of(2010, 3, 20))
                .expeditionPlace("Bogotá")
                .expirationDate(LocalDate.of(2030, 3, 20))
                .licenseInfo(licenseInfo)
                .foreignerInfo(foreignerInfo)
                .additionalData(additionalData)
                .build();

        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_CIUDADANIA, response.getDocumentType());
        assertEquals("1234567890", response.getDocumentNumber());
        assertEquals("JUAN", response.getFirstName());
        assertEquals("CARLOS", response.getSecondName());
        assertEquals("GOMEZ", response.getFirstSurname());
        assertEquals("RODRIGUEZ", response.getSecondSurname());
        assertEquals("M", response.getGender());
        assertEquals("O+", response.getBloodType());
        assertNotNull(response.getLicenseInfo());
        assertNotNull(response.getForeignerInfo());
        assertNotNull(response.getAdditionalData());
    }

    @Test
    @DisplayName("Should test LicenseInfo builder and getters")
    void testLicenseInfoBuilderAndGetters() {
        ColombianDocumentResponse.LicenseInfo info = ColombianDocumentResponse.LicenseInfo.builder()
                .category("C2")
                .categoryExpiration(LocalDate.of(2025, 6, 30))
                .restrictions("Glasses required")
                .serviceType("Público")
                .transitAuthority("MINTRANSPORTE")
                .build();

        assertEquals("C2", info.getCategory());
        assertEquals(LocalDate.of(2025, 6, 30), info.getCategoryExpiration());
        assertEquals("Glasses required", info.getRestrictions());
        assertEquals("Público", info.getServiceType());
        assertEquals("MINTRANSPORTE", info.getTransitAuthority());
    }

    @Test
    @DisplayName("Should test ForeignerInfo builder and getters")
    void testForeignerInfoBuilderAndGetters() {
        ColombianDocumentResponse.ForeignerInfo info = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Ecuador")
                .visaType("Student")
                .entryDate(LocalDate.of(2021, 8, 1))
                .migrationType("Temporary")
                .build();

        assertEquals("Ecuador", info.getCountryOfOrigin());
        assertEquals("Student", info.getVisaType());
        assertEquals(LocalDate.of(2021, 8, 1), info.getEntryDate());
        assertEquals("Temporary", info.getMigrationType());
    }

    @Test
    @DisplayName("Should test LicenseInfo equals and hashCode")
    void testLicenseInfoEqualsHashCode() {
        ColombianDocumentResponse.LicenseInfo info1 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .serviceType("Particular")
                .build();

        ColombianDocumentResponse.LicenseInfo info2 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .serviceType("Particular")
                .build();

        ColombianDocumentResponse.LicenseInfo info3 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("C1")
                .serviceType("Público")
                .build();

        assertEquals(info1, info2);
        assertEquals(info1.hashCode(), info2.hashCode());
        assertNotEquals(info1, info3);
    }

    @Test
    @DisplayName("Should test ForeignerInfo equals and hashCode")
    void testForeignerInfoEqualsHashCode() {
        ColombianDocumentResponse.ForeignerInfo info1 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Peru")
                .visaType("Work")
                .build();

        ColombianDocumentResponse.ForeignerInfo info2 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Peru")
                .visaType("Work")
                .build();

        ColombianDocumentResponse.ForeignerInfo info3 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Chile")
                .visaType("Tourist")
                .build();

        assertEquals(info1, info2);
        assertEquals(info1.hashCode(), info2.hashCode());
        assertNotEquals(info1, info3);
    }

    @Test
    @DisplayName("Should test ColombianDocumentResponse toString")
    void testColombianDocumentResponseToString() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentNumber("123456")
                .firstName("TEST")
                .build();

        String toString = response.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("123456"));
        assertTrue(toString.contains("TEST"));
    }

    // ============ ColombianIdResponse tests ============

    @Test
    @DisplayName("Should build ColombianIdResponse with all fields")
    void testColombianIdResponseAllFields() {
        ColombianIdResponse.AdditionalInfo additionalInfo = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FINGERPRINT123")
                .verificationCode("VERIFY456")
                .build();

        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("12345678")
                .firstName("MARIA")
                .secondName("JOSE")
                .firstSurname("RODRIGUEZ")
                .secondSurname("MARTINEZ")
                .fullName("MARIA JOSE RODRIGUEZ MARTINEZ")
                .gender("F")
                .genderDescription("Femenino")
                .birthDate(LocalDate.of(1985, 6, 20))
                .birthPlace("Medellín")
                .bloodType("A+")
                .documentType("CC")
                .expeditionDate(LocalDate.of(2015, 3, 10))
                .expeditionPlace("Medellín")
                .additionalInfo(additionalInfo)
                .build();

        assertNotNull(response);
        assertEquals("12345678", response.getDocumentNumber());
        assertEquals("MARIA", response.getFirstName());
        assertEquals("JOSE", response.getSecondName());
        assertEquals("RODRIGUEZ", response.getFirstSurname());
        assertEquals("MARTINEZ", response.getSecondSurname());
        assertEquals("F", response.getGender());
        assertEquals("Femenino", response.getGenderDescription());
        assertEquals("A+", response.getBloodType());
        assertEquals("CC", response.getDocumentType());
        assertNotNull(response.getAdditionalInfo());
        assertEquals("900123456-7", response.getAdditionalInfo().getNit());
        assertEquals("FINGERPRINT123", response.getAdditionalInfo().getFingerprint());
        assertEquals("VERIFY456", response.getAdditionalInfo().getVerificationCode());
    }

    @Test
    @DisplayName("Should test ColombianIdResponse AdditionalInfo")
    void testColombianIdResponseAdditionalInfo() {
        ColombianIdResponse.AdditionalInfo info = ColombianIdResponse.AdditionalInfo.builder()
                .nit("800123456-1")
                .fingerprint("FP789")
                .verificationCode("VC123")
                .build();

        assertEquals("800123456-1", info.getNit());
        assertEquals("FP789", info.getFingerprint());
        assertEquals("VC123", info.getVerificationCode());
    }

    @Test
    @DisplayName("Should test ColombianIdResponse equals and hashCode")
    void testColombianIdResponseEqualsHashCode() {
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("11111111")
                .firstName("JUAN")
                .build();

        ColombianIdResponse response2 = ColombianIdResponse.builder()
                .documentNumber("11111111")
                .firstName("JUAN")
                .build();

        ColombianIdResponse response3 = ColombianIdResponse.builder()
                .documentNumber("22222222")
                .firstName("PEDRO")
                .build();

        assertEquals(response1, response2);
        assertEquals(response1.hashCode(), response2.hashCode());
        assertNotEquals(response1, response3);
    }

    // ============ BarcodeResponse tests ============

    @Test
    @DisplayName("Should test BarcodeResponse setters and getters")
    void testBarcodeResponseSettersGetters() {
        BarcodeResponse response = new BarcodeResponse();
        
        response.setRawContent("1234567890123");
        response.setBarcodeType(BarcodeType.EAN_13);
        response.setBarcodeFormat("EAN_13");
        response.setTimestamp(LocalDateTime.of(2024, 1, 15, 10, 30, 0));
        
        Map<String, Object> parsedContent = new HashMap<>();
        parsedContent.put("countryCode", "USA");
        parsedContent.put("manufacturerCode", "12345");
        response.setParsedContent(parsedContent);

        BarcodeResponse.BarcodeMetadata metadata = new BarcodeResponse.BarcodeMetadata();
        metadata.setNumBits(104);
        metadata.setOrientation("HORIZONTAL");
        Map<String, Object> points = new HashMap<>();
        points.put("x1", 10);
        points.put("y1", 20);
        metadata.setResultPoints(points);
        response.setMetadata(metadata);

        assertEquals("1234567890123", response.getRawContent());
        assertEquals(BarcodeType.EAN_13, response.getBarcodeType());
        assertEquals("EAN_13", response.getBarcodeFormat());
        assertNotNull(response.getTimestamp());
        assertNotNull(response.getParsedContent());
        assertEquals("USA", response.getParsedContent().get("countryCode"));
        assertNotNull(response.getMetadata());
        assertEquals(104, response.getMetadata().getNumBits());
        assertEquals("HORIZONTAL", response.getMetadata().getOrientation());
    }

    @Test
    @DisplayName("Should test BarcodeMetadata equals and hashCode")
    void testBarcodeMetadataEqualsHashCode() {
        BarcodeResponse.BarcodeMetadata meta1 = new BarcodeResponse.BarcodeMetadata();
        meta1.setNumBits(100);
        meta1.setOrientation("VERTICAL");

        BarcodeResponse.BarcodeMetadata meta2 = new BarcodeResponse.BarcodeMetadata();
        meta2.setNumBits(100);
        meta2.setOrientation("VERTICAL");

        BarcodeResponse.BarcodeMetadata meta3 = new BarcodeResponse.BarcodeMetadata();
        meta3.setNumBits(200);
        meta3.setOrientation("HORIZONTAL");

        assertEquals(meta1, meta2);
        assertEquals(meta1.hashCode(), meta2.hashCode());
        assertNotEquals(meta1, meta3);
    }

    @Test
    @DisplayName("Should test BarcodeResponse equals and hashCode")
    void testBarcodeResponseEqualsHashCode() {
        BarcodeResponse response1 = new BarcodeResponse();
        response1.setRawContent("ABC123");
        response1.setBarcodeType(BarcodeType.CODE_128);

        BarcodeResponse response2 = new BarcodeResponse();
        response2.setRawContent("ABC123");
        response2.setBarcodeType(BarcodeType.CODE_128);

        BarcodeResponse response3 = new BarcodeResponse();
        response3.setRawContent("XYZ789");
        response3.setBarcodeType(BarcodeType.PDF_417);

        assertEquals(response1, response2);
        assertEquals(response1.hashCode(), response2.hashCode());
        assertNotEquals(response1, response3);
    }

    @Test
    @DisplayName("Should test BarcodeResponse toString")
    void testBarcodeResponseToString() {
        BarcodeResponse response = new BarcodeResponse();
        response.setRawContent("TEST_CONTENT");
        response.setBarcodeType(BarcodeType.PDF_417);

        String toString = response.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("TEST_CONTENT"));
    }

    // ============ BarcodeGenerateRequest tests (using setters, no builder) ============

    @Test
    @DisplayName("Should test BarcodeGenerateRequest with defaults")
    void testBarcodeGenerateRequestDefaults() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("TEST123");

        assertEquals("TEST123", request.getContent());
        assertEquals(BarcodeType.CODE_128, request.getBarcodeType());
        assertEquals(300, request.getWidth());
        assertEquals(100, request.getHeight());
        assertEquals(2, request.getMargin());
    }

    @Test
    @DisplayName("Should test BarcodeGenerateRequest with custom values")
    void testBarcodeGenerateRequestCustomValues() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("CUSTOM");
        request.setBarcodeType(BarcodeType.PDF_417);
        request.setWidth(500);
        request.setHeight(200);
        request.setMargin(5);

        assertEquals("CUSTOM", request.getContent());
        assertEquals(BarcodeType.PDF_417, request.getBarcodeType());
        assertEquals(500, request.getWidth());
        assertEquals(200, request.getHeight());
        assertEquals(5, request.getMargin());
    }

    @Test
    @DisplayName("Should test BarcodeGenerateRequest equals and hashCode")
    void testBarcodeGenerateRequestEqualsHashCode() {
        BarcodeGenerateRequest request1 = new BarcodeGenerateRequest();
        request1.setContent("SAME");
        request1.setBarcodeType(BarcodeType.EAN_13);

        BarcodeGenerateRequest request2 = new BarcodeGenerateRequest();
        request2.setContent("SAME");
        request2.setBarcodeType(BarcodeType.EAN_13);

        BarcodeGenerateRequest request3 = new BarcodeGenerateRequest();
        request3.setContent("DIFFERENT");
        request3.setBarcodeType(BarcodeType.EAN_8);

        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
        assertNotEquals(request1, request3);
    }

    // ============ BarcodeBase64Request tests (record) ============

    @Test
    @DisplayName("Should test BarcodeBase64Request record")
    void testBarcodeBase64Request() {
        BarcodeBase64Request request = new BarcodeBase64Request("SGVsbG8gV29ybGQ=");
        assertEquals("SGVsbG8gV29ybGQ=", request.base64Image());
    }

    @Test
    @DisplayName("Should test BarcodeBase64Request equals and hashCode")
    void testBarcodeBase64RequestEqualsHashCode() {
        BarcodeBase64Request request1 = new BarcodeBase64Request("ABC123");
        BarcodeBase64Request request2 = new BarcodeBase64Request("ABC123");
        BarcodeBase64Request request3 = new BarcodeBase64Request("XYZ789");

        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
        assertNotEquals(request1, request3);
    }

    // ============ BarcodeUrlRequest tests (record) ============

    @Test
    @DisplayName("Should test BarcodeUrlRequest record")
    void testBarcodeUrlRequest() {
        BarcodeUrlRequest request = new BarcodeUrlRequest("https://example.com/barcode.png");
        assertEquals("https://example.com/barcode.png", request.imageUrl());
    }

    @Test
    @DisplayName("Should test BarcodeUrlRequest equals and hashCode")
    void testBarcodeUrlRequestEqualsHashCode() {
        BarcodeUrlRequest request1 = new BarcodeUrlRequest("https://test.com");
        BarcodeUrlRequest request2 = new BarcodeUrlRequest("https://test.com");
        BarcodeUrlRequest request3 = new BarcodeUrlRequest("https://other.com");

        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
        assertNotEquals(request1, request3);
    }

    // ============ Edge cases and null handling ============

    @Test
    @DisplayName("Should handle null fields in ColombianDocumentResponse")
    void testColombianDocumentResponseNullFields() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder().build();

        assertNull(response.getDocumentType());
        assertNull(response.getDocumentNumber());
        assertNull(response.getFirstName());
        assertNull(response.getLicenseInfo());
        assertNull(response.getForeignerInfo());
        assertNull(response.getAdditionalData());
    }

    @Test
    @DisplayName("Should handle null fields in ColombianIdResponse")
    void testColombianIdResponseNullFields() {
        ColombianIdResponse response = ColombianIdResponse.builder().build();

        assertNull(response.getDocumentNumber());
        assertNull(response.getFirstName());
        assertNull(response.getAdditionalInfo());
        assertNull(response.getBloodType());
    }

    @Test
    @DisplayName("Should test equals with null")
    void testEqualsWithNull() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .build();

        assertNotEquals(null, response);
    }

    @Test
    @DisplayName("Should test equals with different object type")
    void testEqualsWithDifferentType() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .build();

        assertNotEquals("String object", response);
        assertNotEquals(Integer.valueOf(123), response);
    }

    @Test
    @DisplayName("Should test LicenseInfo with null fields")
    void testLicenseInfoNullFields() {
        ColombianDocumentResponse.LicenseInfo info = ColombianDocumentResponse.LicenseInfo.builder().build();

        assertNull(info.getCategory());
        assertNull(info.getCategoryExpiration());
        assertNull(info.getRestrictions());
        assertNull(info.getServiceType());
        assertNull(info.getTransitAuthority());
    }

    @Test
    @DisplayName("Should test ForeignerInfo with null fields")
    void testForeignerInfoNullFields() {
        ColombianDocumentResponse.ForeignerInfo info = ColombianDocumentResponse.ForeignerInfo.builder().build();

        assertNull(info.getCountryOfOrigin());
        assertNull(info.getVisaType());
        assertNull(info.getEntryDate());
        assertNull(info.getMigrationType());
    }

    @Test
    @DisplayName("Should test BarcodeMetadata with null fields")
    void testBarcodeMetadataNullFields() {
        BarcodeResponse.BarcodeMetadata metadata = new BarcodeResponse.BarcodeMetadata();

        assertNull(metadata.getNumBits());
        assertNull(metadata.getOrientation());
        assertNull(metadata.getResultPoints());
    }

    @Test
    @DisplayName("Should test AdditionalInfo with null fields")
    void testAdditionalInfoNullFields() {
        ColombianIdResponse.AdditionalInfo info = ColombianIdResponse.AdditionalInfo.builder().build();

        assertNull(info.getNit());
        assertNull(info.getFingerprint());
        assertNull(info.getVerificationCode());
    }

    // ============ toString tests ============

    @Test
    @DisplayName("Should test LicenseInfo toString")
    void testLicenseInfoToString() {
        ColombianDocumentResponse.LicenseInfo info = ColombianDocumentResponse.LicenseInfo.builder()
                .category("A1")
                .serviceType("Particular")
                .build();

        String toString = info.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("A1"));
    }

    @Test
    @DisplayName("Should test ForeignerInfo toString")
    void testForeignerInfoToString() {
        ColombianDocumentResponse.ForeignerInfo info = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Brazil")
                .build();

        String toString = info.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("Brazil"));
    }

    @Test
    @DisplayName("Should test BarcodeMetadata toString")
    void testBarcodeMetadataToString() {
        BarcodeResponse.BarcodeMetadata metadata = new BarcodeResponse.BarcodeMetadata();
        metadata.setNumBits(50);
        metadata.setOrientation("DIAGONAL");

        String toString = metadata.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("50"));
    }

    @Test
    @DisplayName("Should test AdditionalInfo toString")
    void testAdditionalInfoToString() {
        ColombianIdResponse.AdditionalInfo info = ColombianIdResponse.AdditionalInfo.builder()
                .nit("123456789")
                .build();

        String toString = info.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("123456789"));
    }

    @Test
    @DisplayName("Should test BarcodeGenerateRequest toString")
    void testBarcodeGenerateRequestToString() {
        BarcodeGenerateRequest request = new BarcodeGenerateRequest();
        request.setContent("TestContent");
        request.setBarcodeType(BarcodeType.CODE_39);

        String toString = request.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("TestContent"));
    }
}
