package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ColombianDocumentResponse Tests")
class ColombianDocumentResponseTest {

    @Test
    @DisplayName("Builder should create response with all fields")
    void testBuilderAllFields() {
        Map<String, Object> additionalData = new HashMap<>();
        additionalData.put("key", "value");
        
        LocalDate birthDate = LocalDate.of(1990, 5, 15);
        LocalDate expeditionDate = LocalDate.of(2010, 3, 20);
        LocalDate categoryExpiration = LocalDate.of(2030, 3, 20);
        
        ColombianDocumentResponse.LicenseInfo licenseInfo = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(categoryExpiration)
                .serviceType("Particular")
                .restrictions("Ninguna")
                .transitAuthority("SIMIT")
                .build();
        
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentTypeDescription("Cédula de Ciudadanía")
                .documentNumber("1234567890")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .fullName("Juan Carlos Pérez Gómez")
                .gender("M")
                .genderDescription("Male")
                .birthDate(birthDate)
                .birthPlace("11001")
                .bloodType("O+")
                .expeditionDate(expeditionDate)
                .expeditionPlace("Bogotá")
                .nationality("Colombian")
                .licenseInfo(licenseInfo)
                .additionalData(additionalData)
                .build();
        
        assertNotNull(response);
        assertEquals(DocumentType.CEDULA_CIUDADANIA, response.getDocumentType());
        assertEquals("Cédula de Ciudadanía", response.getDocumentTypeDescription());
        assertEquals("1234567890", response.getDocumentNumber());
        assertEquals("Juan", response.getFirstName());
        assertEquals("Carlos", response.getSecondName());
        assertEquals("Pérez", response.getFirstSurname());
        assertEquals("Gómez", response.getSecondSurname());
        assertEquals("Juan Carlos Pérez Gómez", response.getFullName());
        assertEquals("M", response.getGender());
        assertEquals("Male", response.getGenderDescription());
        assertEquals(birthDate, response.getBirthDate());
        assertEquals("11001", response.getBirthPlace());
        assertEquals("O+", response.getBloodType());
        assertEquals(expeditionDate, response.getExpeditionDate());
        assertEquals("Bogotá", response.getExpeditionPlace());
        assertEquals("Colombian", response.getNationality());
        assertNotNull(response.getLicenseInfo());
        assertEquals("B1", response.getLicenseInfo().getCategory());
        assertEquals(categoryExpiration, response.getLicenseInfo().getCategoryExpiration());
        assertNotNull(response.getAdditionalData());
        assertEquals("value", response.getAdditionalData().get("key"));
    }

    @Test
    @DisplayName("Builder should create response with minimal fields")
    void testBuilderMinimalFields() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentType(DocumentType.UNKNOWN)
                .documentNumber("123")
                .build();
        
        assertNotNull(response);
        assertEquals(DocumentType.UNKNOWN, response.getDocumentType());
        assertEquals("123", response.getDocumentNumber());
        assertNull(response.getFirstName());
        assertNull(response.getLicenseInfo());
    }

    @Test
    @DisplayName("LicenseInfo builder should work correctly")
    void testLicenseInfoBuilder() {
        LocalDate categoryExpiration = LocalDate.of(2030, 1, 1);
        
        ColombianDocumentResponse.LicenseInfo licenseInfo = ColombianDocumentResponse.LicenseInfo.builder()
                .category("C1")
                .categoryExpiration(categoryExpiration)
                .serviceType("Público")
                .restrictions("Lentes")
                .transitAuthority("Secretaría de Movilidad")
                .build();
        
        assertNotNull(licenseInfo);
        assertEquals("C1", licenseInfo.getCategory());
        assertEquals(categoryExpiration, licenseInfo.getCategoryExpiration());
        assertEquals("Público", licenseInfo.getServiceType());
        assertEquals("Lentes", licenseInfo.getRestrictions());
        assertEquals("Secretaría de Movilidad", licenseInfo.getTransitAuthority());
    }

    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValues() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentType(DocumentType.UNKNOWN)
                .documentNumber(null)
                .firstName(null)
                .licenseInfo(null)
                .build();
        
        assertNotNull(response);
        assertNull(response.getDocumentNumber());
        assertNull(response.getFirstName());
        assertNull(response.getLicenseInfo());
    }

    @Test
    @DisplayName("Equals and hashCode should work correctly")
    void testEqualsAndHashCode() {
        LocalDate birthDate = LocalDate.of(1990, 5, 15);
        
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("1234567890")
                .firstName("Juan")
                .birthDate(birthDate)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("1234567890")
                .firstName("Juan")
                .birthDate(birthDate)
                .build();
        
        assertEquals(response1, response2);
        assertEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    @DisplayName("Equals should return false for different objects")
    void testEqualsDifferentObjects() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("1234567890")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_EXTRANJERIA)
                .documentNumber("9876543210")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should handle different field combinations")
    void testEqualsFieldCombinations() {
        ColombianDocumentResponse base = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .build();
        
        // Different firstName
        ColombianDocumentResponse diff1 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .firstName("Pedro")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .build();
        assertNotEquals(base, diff1);
        
        // Different secondName
        ColombianDocumentResponse diff2 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .firstName("Juan")
                .secondName("Luis")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .build();
        assertNotEquals(base, diff2);
        
        // Different surnames
        ColombianDocumentResponse diff3 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("López")
                .secondSurname("García")
                .build();
        assertNotEquals(base, diff3);
    }

    @Test
    @DisplayName("Equals should handle date and complex fields")
    void testEqualsComplexFields() {
        LocalDate birthDate = LocalDate.of(1990, 1, 1);
        LocalDate expeditionDate = LocalDate.of(2010, 1, 1);
        
        ColombianDocumentResponse.LicenseInfo license = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .build();
        
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.LICENCIA_CONDUCCION)
                .documentNumber("123")
                .birthDate(birthDate)
                .expeditionDate(expeditionDate)
                .licenseInfo(license)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.LICENCIA_CONDUCCION)
                .documentNumber("123")
                .birthDate(birthDate)
                .expeditionDate(expeditionDate)
                .licenseInfo(license)
                .build();
        
        assertEquals(response1, response2);
        
        // Different birthDate
        ColombianDocumentResponse diff1 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.LICENCIA_CONDUCCION)
                .documentNumber("123")
                .birthDate(LocalDate.of(1995, 1, 1))
                .expeditionDate(expeditionDate)
                .licenseInfo(license)
                .build();
        assertNotEquals(response1, diff1);
        
        // Different licenseInfo
        ColombianDocumentResponse diff2 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.LICENCIA_CONDUCCION)
                .documentNumber("123")
                .birthDate(birthDate)
                .expeditionDate(expeditionDate)
                .licenseInfo(ColombianDocumentResponse.LicenseInfo.builder().category("C1").build())
                .build();
        assertNotEquals(response1, diff2);
    }

    @Test
    @DisplayName("Equals should handle null and self comparison")
    void testEqualsNullAndSelf() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .build();
        
        assertEquals(response, response);
        assertNotEquals(null, response);
        assertNotEquals("string", response);
    }

    @Test
    @DisplayName("ToString should contain key fields")
    void testToString() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("1234567890")
                .firstName("Juan")
                .build();
        
        String toString = response.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("1234567890"));
        assertTrue(toString.contains("Juan"));
    }

    @Test
    @DisplayName("LicenseInfo equals should work correctly")
    void testLicenseInfoEquals() {
        LocalDate expiration = LocalDate.of(2030, 1, 1);
        
        ColombianDocumentResponse.LicenseInfo license1 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .serviceType("Particular")
                .build();
        
        ColombianDocumentResponse.LicenseInfo license2 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .serviceType("Particular")
                .build();
        
        assertEquals(license1, license2);
        assertEquals(license1.hashCode(), license2.hashCode());
        
        ColombianDocumentResponse.LicenseInfo different = ColombianDocumentResponse.LicenseInfo.builder()
                .category("C1")
                .categoryExpiration(expiration)
                .serviceType("Particular")
                .build();
        
        assertNotEquals(license1, different);
    }

    @Test
    @DisplayName("ForeignerInfo equals should work correctly")
    void testForeignerInfoEquals() {
        LocalDate entryDate = LocalDate.of(2025, 12, 31);
        
        ColombianDocumentResponse.ForeignerInfo foreigner1 = ColombianDocumentResponse.ForeignerInfo.builder()
                .visaType("TP-7")
                .entryDate(entryDate)
                .countryOfOrigin("USA")
                .migrationType("Temporal")
                .build();
        
        ColombianDocumentResponse.ForeignerInfo foreigner2 = ColombianDocumentResponse.ForeignerInfo.builder()
                .visaType("TP-7")
                .entryDate(entryDate)
                .countryOfOrigin("USA")
                .migrationType("Temporal")
                .build();
        
        assertEquals(foreigner1, foreigner2);
        assertEquals(foreigner1.hashCode(), foreigner2.hashCode());
        
        ColombianDocumentResponse.ForeignerInfo different = ColombianDocumentResponse.ForeignerInfo.builder()
                .visaType("TP-4")
                .entryDate(entryDate)
                .countryOfOrigin("USA")
                .migrationType("Temporal")
                .build();
        
        assertNotEquals(foreigner1, different);
    }

    @Test
    @DisplayName("Response with ForeignerInfo should work correctly")
    void testResponseWithForeignerInfo() {
        ColombianDocumentResponse.ForeignerInfo foreignerInfo = ColombianDocumentResponse.ForeignerInfo.builder()
                .visaType("TP-7")
                .countryOfOrigin("USA")
                .migrationType("Temporal")
                .build();
        
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_EXTRANJERIA)
                .documentNumber("987654")
                .firstName("John")
                .nationality("American")
                .foreignerInfo(foreignerInfo)
                .build();
        
        assertNotNull(response.getForeignerInfo());
        assertEquals("TP-7", response.getForeignerInfo().getVisaType());
        assertEquals("USA", response.getForeignerInfo().getCountryOfOrigin());
        assertEquals("Temporal", response.getForeignerInfo().getMigrationType());
    }

    @Test
    @DisplayName("CanEqual should work correctly")
    void testCanEqual() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .build();
        
        assertTrue(response.canEqual(response));
        assertTrue(response.canEqual(ColombianDocumentResponse.builder().documentNumber("456").build()));
        assertFalse(response.canEqual(new Object()));
        assertFalse(response.canEqual(null));
    }

    @Test
    @DisplayName("Equals should handle all document types")
    void testEqualsAllDocumentTypes() {
        for (DocumentType type : DocumentType.values()) {
            ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                    .documentType(type)
                    .documentNumber("123")
                    .build();
            
            ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                    .documentType(type)
                    .documentNumber("123")
                    .build();
            
            assertEquals(response1, response2);
        }
    }

    @Test
    @DisplayName("Additional data map should work correctly")
    void testAdditionalDataMap() {
        Map<String, Object> data1 = new HashMap<>();
        data1.put("field1", "value1");
        data1.put("field2", 123);
        
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .additionalData(data1)
                .build();
        
        Map<String, Object> data2 = new HashMap<>();
        data2.put("field1", "value1");
        data2.put("field2", 123);
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .additionalData(data2)
                .build();
        
        assertEquals(response1, response2);
        
        // Different additional data
        Map<String, Object> data3 = new HashMap<>();
        data3.put("field1", "different");
        
        ColombianDocumentResponse response3 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .additionalData(data3)
                .build();
        
        assertNotEquals(response1, response3);
    }

    @Test
    @DisplayName("Equals should handle null fields in nested objects")
    void testEqualsNullNestedFields() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .firstName("Juan")
                .licenseInfo(null)
                .foreignerInfo(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .firstName("Juan")
                .licenseInfo(null)
                .foreignerInfo(null)
                .build();
        
        assertEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should handle all date combinations")
    void testEqualsAllDateCombinations() {
        LocalDate date1 = LocalDate.of(2020, 1, 1);
        LocalDate date2 = LocalDate.of(2021, 1, 1);
        
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .birthDate(date1)
                .expeditionDate(date1)
                .expirationDate(date1)
                .build();
        
        // Different expirationDate
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .birthDate(date1)
                .expeditionDate(date1)
                .expirationDate(date2)
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should handle blood type and fingerprint")
    void testEqualsBloodTypeAndFingerprint() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .bloodType("O+")
                .fingerprint("FP123")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .bloodType("O+")
                .fingerprint("FP123")
                .build();
        
        assertEquals(response1, response2);
        
        // Different fingerprint
        ColombianDocumentResponse response3 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .bloodType("O+")
                .fingerprint("FP999")
                .build();
        
        assertNotEquals(response1, response3);
    }

    @Test
    @DisplayName("Equals should handle expedition place variations")
    void testEqualsExpeditionPlace() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .expeditionPlace("Bogotá")
                .birthPlace("Cali")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .expeditionPlace("Bogotá")
                .birthPlace("Cali")
                .build();
        
        assertEquals(response1, response2);
        
        // Different birthPlace
        ColombianDocumentResponse response3 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .expeditionPlace("Bogotá")
                .birthPlace("Medellín")
                .build();
        
        assertNotEquals(response1, response3);
    }

    @Test
    @DisplayName("Equals should handle nationality variations")
    void testEqualsNationality() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .nationality("Colombian")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .nationality("Colombian")
                .build();
        
        assertEquals(response1, response2);
        
        ColombianDocumentResponse response3 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .nationality("American")
                .build();
        
        assertNotEquals(response1, response3);
    }

    @Test
    @DisplayName("HashCode should be consistent with equals")
    void testHashCodeConsistency() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .firstName("Juan")
                .firstSurname("Pérez")
                .gender("M")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentNumber("123")
                .firstName("Juan")
                .firstSurname("Pérez")
                .gender("M")
                .build();
        
        assertEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    @DisplayName("LicenseInfo should handle all field variations")
    void testLicenseInfoAllFields() {
        LocalDate expiration = LocalDate.of(2030, 1, 1);
        
        ColombianDocumentResponse.LicenseInfo license1 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .restrictions("Ninguna")
                .serviceType("Particular")
                .transitAuthority("SIMIT")
                .build();
        
        ColombianDocumentResponse.LicenseInfo license2 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .restrictions("Ninguna")
                .serviceType("Particular")
                .transitAuthority("SIMIT")
                .build();
        
        assertEquals(license1, license2);
        
        // Different serviceType
        ColombianDocumentResponse.LicenseInfo license3 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .restrictions("Ninguna")
                .serviceType("Público")
                .transitAuthority("SIMIT")
                .build();
        
        assertNotEquals(license1, license3);
        
        // Different transitAuthority
        ColombianDocumentResponse.LicenseInfo license4 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .categoryExpiration(expiration)
                .restrictions("Ninguna")
                .serviceType("Particular")
                .transitAuthority("Other")
                .build();
        
        assertNotEquals(license1, license4);
    }

    @Test
    @DisplayName("ForeignerInfo should handle all field variations")
    void testForeignerInfoAllFields() {
        LocalDate entryDate = LocalDate.of(2020, 1, 1);
        
        ColombianDocumentResponse.ForeignerInfo foreigner1 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("USA")
                .visaType("TP-7")
                .entryDate(entryDate)
                .migrationType("Temporal")
                .build();
        
        ColombianDocumentResponse.ForeignerInfo foreigner2 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("USA")
                .visaType("TP-7")
                .entryDate(entryDate)
                .migrationType("Temporal")
                .build();
        
        assertEquals(foreigner1, foreigner2);
        
        // Different countryOfOrigin
        ColombianDocumentResponse.ForeignerInfo foreigner3 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("Canada")
                .visaType("TP-7")
                .entryDate(entryDate)
                .migrationType("Temporal")
                .build();
        
        assertNotEquals(foreigner1, foreigner3);
        
        // Different entryDate
        ColombianDocumentResponse.ForeignerInfo foreigner4 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("USA")
                .visaType("TP-7")
                .entryDate(LocalDate.of(2021, 1, 1))
                .migrationType("Temporal")
                .build();
        
        assertNotEquals(foreigner1, foreigner4);
        
        // Different migrationType
        ColombianDocumentResponse.ForeignerInfo foreigner5 = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("USA")
                .visaType("TP-7")
                .entryDate(entryDate)
                .migrationType("Permanent")
                .build();
        
        assertNotEquals(foreigner1, foreigner5);
    }

    @Test
    @DisplayName("Should use setters correctly")
    void testSetters() {
        ColombianDocumentResponse response = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .build();
        
        response.setFirstName("Carlos");
        response.setSecondName("Alberto");
        response.setFirstSurname("García");
        response.setSecondSurname("López");
        response.setFullName("Carlos Alberto García López");
        response.setGender("M");
        response.setGenderDescription("Masculino");
        response.setBirthDate(LocalDate.of(1990, 5, 15));
        response.setBirthPlace("Bogotá");
        response.setBloodType("A+");
        response.setNationality("Colombian");
        response.setFingerprint("FP123");
        response.setExpeditionDate(LocalDate.of(2010, 1, 1));
        response.setExpeditionPlace("Bogotá");
        response.setExpirationDate(LocalDate.of(2030, 1, 1));
        
        assertEquals("Carlos", response.getFirstName());
        assertEquals("Alberto", response.getSecondName());
        assertEquals("García", response.getFirstSurname());
        assertEquals("López", response.getSecondSurname());
        assertEquals("Carlos Alberto García López", response.getFullName());
        assertEquals("M", response.getGender());
        assertEquals("Masculino", response.getGenderDescription());
        assertEquals(LocalDate.of(1990, 5, 15), response.getBirthDate());
        assertEquals("Bogotá", response.getBirthPlace());
        assertEquals("A+", response.getBloodType());
        assertEquals("Colombian", response.getNationality());
        assertEquals("FP123", response.getFingerprint());
        assertEquals(LocalDate.of(2010, 1, 1), response.getExpeditionDate());
        assertEquals("Bogotá", response.getExpeditionPlace());
        assertEquals(LocalDate.of(2030, 1, 1), response.getExpirationDate());
    }

    @Test
    @DisplayName("Equals should detect differences in firstName when null")
    void testEqualsFirstNameNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .firstName(null)
                .firstSurname("García")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .firstSurname("García")
                .build();
        
        assertNotEquals(response1, response2);
        assertNotEquals(response2, response1);
    }

    @Test
    @DisplayName("Equals should detect differences in secondName when null")
    void testEqualsSecondNameNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .secondName(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .secondName("Carlos")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in firstSurname when null")
    void testEqualsFirstSurnameNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .firstSurname(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .firstSurname("Pérez")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in secondSurname when null")
    void testEqualsSecondSurnameNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .secondSurname(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .secondSurname("López")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in fullName when null")
    void testEqualsFullNameNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .fullName(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .fullName("Juan Pérez")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in gender when null")
    void testEqualsGenderNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .gender(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .gender("M")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in genderDescription when null")
    void testEqualsGenderDescriptionNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .genderDescription(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .genderDescription("Masculino")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in birthDate when null")
    void testEqualsBirthDateNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .birthDate(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .birthDate(LocalDate.of(1990, 1, 1))
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in birthPlace when null")
    void testEqualsBirthPlaceNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .birthPlace(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .birthPlace("Bogotá")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in bloodType when null")
    void testEqualsBloodTypeNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .bloodType(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .bloodType("O+")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in nationality when null")
    void testEqualsNationalityNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .nationality(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .nationality("Colombian")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in fingerprint when null")
    void testEqualsFingerprintNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .fingerprint(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .fingerprint("FP123")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in expeditionDate when null")
    void testEqualsExpeditionDateNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .expeditionDate(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .expeditionDate(LocalDate.of(2010, 1, 1))
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in expeditionPlace when null")
    void testEqualsExpeditionPlaceNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .expeditionPlace(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .expeditionPlace("Bogotá")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in expirationDate when null")
    void testEqualsExpirationDateNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .expirationDate(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .expirationDate(LocalDate.of(2030, 1, 1))
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in licenseInfo when null")
    void testEqualsLicenseInfoNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .licenseInfo(null)
                .build();
        
        ColombianDocumentResponse.LicenseInfo licenseInfo = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .licenseInfo(licenseInfo)
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should detect differences in foreignerInfo when null")
    void testEqualsForeignerInfoNull() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .foreignerInfo(null)
                .build();
        
        ColombianDocumentResponse.ForeignerInfo foreignerInfo = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin("USA")
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .foreignerInfo(foreignerInfo)
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should handle multiple null fields")
    void testEqualsMultipleNullFields() {
        ColombianDocumentResponse response1 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .firstName(null)
                .secondName(null)
                .bloodType(null)
                .build();
        
        ColombianDocumentResponse response2 = ColombianDocumentResponse.builder()
                .documentNumber("123")
                .firstName(null)
                .secondName(null)
                .bloodType(null)
                .build();
        
        assertEquals(response1, response2);
    }

    @Test
    @DisplayName("LicenseInfo equals should detect null category")
    void testLicenseInfoCategoryNull() {
        ColombianDocumentResponse.LicenseInfo license1 = ColombianDocumentResponse.LicenseInfo.builder()
                .category(null)
                .build();
        
        ColombianDocumentResponse.LicenseInfo license2 = ColombianDocumentResponse.LicenseInfo.builder()
                .category("B1")
                .build();
        
        assertNotEquals(license1, license2);
    }

    @Test
    @DisplayName("LicenseInfo equals should detect null restrictions")
    void testLicenseInfoRestrictionsNull() {
        ColombianDocumentResponse.LicenseInfo license1 = ColombianDocumentResponse.LicenseInfo.builder()
                .restrictions(null)
                .build();
        
        ColombianDocumentResponse.LicenseInfo license2 = ColombianDocumentResponse.LicenseInfo.builder()
                .restrictions("Ninguna")
                .build();
        
        assertNotEquals(license1, license2);
    }

    @Test
    @DisplayName("ForeignerInfo equals should detect null visaType")
    void testForeignerInfoVisaTypeNull() {
        ColombianDocumentResponse.ForeignerInfo foreigner1 = ColombianDocumentResponse.ForeignerInfo.builder()
                .visaType(null)
                .build();
        
        ColombianDocumentResponse.ForeignerInfo foreigner2 = ColombianDocumentResponse.ForeignerInfo.builder()
                .visaType("TP-7")
                .build();
        
        assertNotEquals(foreigner1, foreigner2);
    }
}
