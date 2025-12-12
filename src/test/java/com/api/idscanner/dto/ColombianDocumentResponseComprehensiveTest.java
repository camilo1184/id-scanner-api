package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ColombianDocumentResponse Comprehensive Tests")
class ColombianDocumentResponseComprehensiveTest {

    @Test
    @DisplayName("Should create LicenseInfo with all fields")
    void testLicenseInfoBuilder() {
        LocalDate expiration = LocalDate.of(2030, 12, 31);
        
        ColombianDocumentResponse.LicenseInfo licenseInfo = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .restrictions("Lentes")
                .serviceType("Particular")
                .transitAuthority("SIMIT")
                .build();
        
        assertNotNull(licenseInfo);
        assertEquals("B1", licenseInfo.getCategory());
        assertEquals(expiration, licenseInfo.getCategoryExpiration());
        assertEquals("Lentes", licenseInfo.getRestrictions());
        assertEquals("Particular", licenseInfo.getServiceType());
        assertEquals("SIMIT", licenseInfo.getTransitAuthority());
    }

    @Test
    @DisplayName("Should set and get LicenseInfo fields")
    void testLicenseInfoGettersAndSetters() {
        ColombianDocumentResponse.LicenseInfo licenseInfo = ColombianDocumentResponse.LicenseInfo.builder().build();
        LocalDate expiration = LocalDate.of(2025, 6, 15);
        
        licenseInfo.setCategory("C1");
        licenseInfo.setCategoryExpiration(expiration);
        licenseInfo.setRestrictions("Ninguna");
        licenseInfo.setServiceType("Público");
        licenseInfo.setTransitAuthority("RUNT");
        
        assertEquals("C1", licenseInfo.getCategory());
        assertEquals(expiration, licenseInfo.getCategoryExpiration());
        assertEquals("Ninguna", licenseInfo.getRestrictions());
        assertEquals("Público", licenseInfo.getServiceType());
        assertEquals("RUNT", licenseInfo.getTransitAuthority());
    }

    @Test
    @DisplayName("Should test LicenseInfo equals method")
    void testLicenseInfoEquals() {
        LocalDate expiration = LocalDate.of(2030, 12, 31);
        
        ColombianDocumentResponse.LicenseInfo info1 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .build();
        
        ColombianDocumentResponse.LicenseInfo info2 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .build();
        
        ColombianDocumentResponse.LicenseInfo info3 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("A2")
                .categoryExpiration(expiration)
                .build();
        
        assertEquals(info1, info2);
        assertNotEquals(info1, info3);
        assertNotEquals(null, info1);
    }

    @Test
    @DisplayName("Should test LicenseInfo hashCode method")
    void testLicenseInfoHashCode() {
        LocalDate expiration = LocalDate.of(2030, 12, 31);
        
        ColombianDocumentResponse.LicenseInfo info1 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .build();
        
        ColombianDocumentResponse.LicenseInfo info2 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .build();
        
        assertEquals(info1.hashCode(), info2.hashCode());
    }

    @Test
    @DisplayName("Should test LicenseInfo toString method")
    void testLicenseInfoToString() {
        ColombianDocumentResponse.LicenseInfo licenseInfo = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .build();
        
        String toString = licenseInfo.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("B1"));
    }

    @Test
    @DisplayName("Should create ForeignerInfo with all fields")
    void testForeignerInfoBuilder() {
        LocalDate entryDate = LocalDate.of(2020, 1, 15);
        
        ColombianDocumentResponse.ForeignerInfo foreignerInfo = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Venezuela")
                .visaType("M")
                .entryDate(entryDate)
                .migrationType("Trabajo")
                .build();
        
        assertNotNull(foreignerInfo);
        assertEquals("Venezuela", foreignerInfo.getCountryOfOrigin());
        assertEquals("M", foreignerInfo.getVisaType());
        assertEquals(entryDate, foreignerInfo.getEntryDate());
        assertEquals("Trabajo", foreignerInfo.getMigrationType());
    }

    @Test
    @DisplayName("Should set and get ForeignerInfo fields")
    void testForeignerInfoGettersAndSetters() {
        ColombianDocumentResponse.ForeignerInfo foreignerInfo = ColombianDocumentResponse.ForeignerInfo.builder().build();
        LocalDate entryDate = LocalDate.of(2019, 5, 20);
        
        foreignerInfo.setCountryOfOrigin("Ecuador");
        foreignerInfo.setVisaType("TP");
        foreignerInfo.setEntryDate(entryDate);
        foreignerInfo.setMigrationType("Turismo");
        
        assertEquals("Ecuador", foreignerInfo.getCountryOfOrigin());
        assertEquals("TP", foreignerInfo.getVisaType());
        assertEquals(entryDate, foreignerInfo.getEntryDate());
        assertEquals("Turismo", foreignerInfo.getMigrationType());
    }

    @Test
    @DisplayName("Should test ForeignerInfo equals method")
    void testForeignerInfoEquals() {
        ColombianDocumentResponse.ForeignerInfo info1 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Venezuela")
                .visaType("M")
                .build();
        
        ColombianDocumentResponse.ForeignerInfo info2 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Venezuela")
                .visaType("M")
                .build();
        
        ColombianDocumentResponse.ForeignerInfo info3 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Ecuador")
                .visaType("TP")
                .build();
        
        assertEquals(info1, info2);
        assertNotEquals(info1, info3);
    }

    @Test
    @DisplayName("Should test ForeignerInfo hashCode method")
    void testForeignerInfoHashCode() {
        ColombianDocumentResponse.ForeignerInfo info1 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Venezuela")
                .visaType("M")
                .build();
        
        ColombianDocumentResponse.ForeignerInfo info2 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Venezuela")
                .visaType("M")
                .build();
        
        assertEquals(info1.hashCode(), info2.hashCode());
    }

    @Test
    @DisplayName("Should test ForeignerInfo toString method")
    void testForeignerInfoToString() {
        ColombianDocumentResponse.ForeignerInfo foreignerInfo = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Venezuela")
                .build();
        
        String toString = foreignerInfo.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("Venezuela"));
    }

    @Test
    @DisplayName("Should create complete document response with all nested objects")
    void testCompleteDocumentResponse() {
        LocalDate birthDate = LocalDate.of(1990, 5, 15);
        LocalDate expeditionDate = LocalDate.of(2015, 3, 20);
        LocalDate expirationDate = LocalDate.of(2025, 3, 20);
        LocalDate categoryExpiration = LocalDate.of(2030, 3, 20);
        LocalDate entryDate = LocalDate.of(2020, 1, 15);
        
        Map<String, Object> additionalData = new HashMap<>();
        additionalData.put("key1", "value1");
        additionalData.put("key2", 123);
        
        ColombianDocumentResponse.LicenseInfo licenseInfo = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(categoryExpiration)
                .restrictions("Lentes")
                .serviceType("Particular")
                .transitAuthority("SIMIT")
                .build();
        
        ColombianDocumentResponse.ForeignerInfo foreignerInfo = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Venezuela")
                .visaType("M")
                .entryDate(entryDate)
                .migrationType("Trabajo")
                .build();
        
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentType(DocumentType.LICENCIA_CONDUCCION)
                .documentTypeDescription("Licencia de Conducción")
                .documentNumber("1234567890")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .fullName("Juan Carlos Pérez Gómez")
                .gender("M")
                .genderDescription("Masculino")
                .birthDate(birthDate)
                .birthPlace("11001")
                .nationality("Colombiana")
                .bloodType("O+")
                .fingerprint("FP12345")
                .expeditionDate(expeditionDate)
                .expeditionPlace("Bogotá")
                .expirationDate(expirationDate)
                .licenseInfo(licenseInfo)
                .foreignerInfo(foreignerInfo)
                .additionalData(additionalData)
                .build();
        
        assertNotNull(response);
        assertEquals(DocumentType.LICENCIA_CONDUCCION, response.getDocumentType());
        assertEquals("1234567890", response.getDocumentNumber());
        assertEquals("Juan Carlos Pérez Gómez", response.getFullName());
        assertNotNull(response.getLicenseInfo());
        assertEquals("B1", response.getLicenseInfo().getCategory());
        assertNotNull(response.getForeignerInfo());
        assertEquals("Venezuela", response.getForeignerInfo().getCountryOfOrigin());
        assertNotNull(response.getAdditionalData());
        assertEquals("value1", response.getAdditionalData().get("key1"));
        assertEquals(123, response.getAdditionalData().get("key2"));
    }

    @Test
    @DisplayName("Should test document response equals method")
    void testDocumentResponseEquals() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        ColombianDocumentResponse response3 = ColombianDocumentResponse.builder()
                .documentNumber("987654321")
                .firstName("Pedro")
                .build();
        
        assertEquals(response1, response2);
        assertNotEquals(response1, response3);
        assertNotEquals(null, response1);
    }

    @Test
    @DisplayName("Should test document response hashCode method")
    void testDocumentResponseHashCode() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        assertEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    @DisplayName("Should test document response toString method")
    void testDocumentResponseToString() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        String toString = response.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("123456789"));
        assertTrue(toString.contains("Juan"));
    }

    @Test
    @DisplayName("Should handle null nested objects")
    void testNullNestedObjects() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentNumber("123456789")
                .licenseInfo(null)
                .foreignerInfo(null)
                .additionalData(null)
                .build();
        
        assertNotNull(response);
        assertNull(response.getLicenseInfo());
        assertNull(response.getForeignerInfo());
        assertNull(response.getAdditionalData());
    }

    @Test
    @DisplayName("Should handle empty additional data map")
    void testEmptyAdditionalData() {
        Map<String, Object> emptyMap = new HashMap<>();
        
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentNumber("123456789")
                .additionalData(emptyMap)
                .build();
        
        assertNotNull(response);
        assertNotNull(response.getAdditionalData());
        assertTrue(response.getAdditionalData().isEmpty());
    }
}
