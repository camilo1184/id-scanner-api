package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ColombianIdResponse Comprehensive Tests")
class ColombianIdResponseComprehensiveTest {

    @Test
    @DisplayName("Should create response with builder")
    void testBuilder() {
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        assertNotNull(response);
        assertEquals("123456789", response.getDocumentNumber());
        assertEquals("Juan", response.getFirstName());
    }

    @Test
    @DisplayName("Should set and get all fields")
    void testGettersAndSetters() {
        ColombianIdResponse response = ColombianIdResponse.builder().build();
        response.setDocumentNumber("987654321");
        response.setFirstName("María");
        response.setSecondName("José");
        response.setFirstSurname("García");
        response.setSecondSurname("López");
        response.setFullName("María José García López");
        response.setGender("F");
        response.setGenderDescription("Femenino");
        response.setBirthDate(LocalDate.of(1985, 3, 15));
        response.setBloodType("A+");
        response.setDocumentType("Cédula de Ciudadanía");
        response.setExpeditionDate(LocalDate.of(2010, 5, 20));
        response.setExpeditionPlace("11001");
        response.setBirthPlace("76001");
        
        assertEquals("987654321", response.getDocumentNumber());
        assertEquals("María", response.getFirstName());
        assertEquals("José", response.getSecondName());
        assertEquals("García", response.getFirstSurname());
        assertEquals("López", response.getSecondSurname());
        assertEquals("María José García López", response.getFullName());
        assertEquals("F", response.getGender());
        assertEquals("Femenino", response.getGenderDescription());
        assertEquals(LocalDate.of(1985, 3, 15), response.getBirthDate());
        assertEquals("A+", response.getBloodType());
        assertEquals("Cédula de Ciudadanía", response.getDocumentType());
        assertEquals(LocalDate.of(2010, 5, 20), response.getExpeditionDate());
        assertEquals("11001", response.getExpeditionPlace());
        assertEquals("76001", response.getBirthPlace());
    }

    @Test
    @DisplayName("Should test equals method")
    void testEquals() {
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        ColombianIdResponse response2 = ColombianIdResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        ColombianIdResponse response3 = ColombianIdResponse.builder()
                .documentNumber("987654321")
                .firstName("Pedro")
                .build();
        
        assertEquals(response1, response2);
        assertNotEquals(response1, response3);
        assertNotEquals(null, response1);
        assertNotEquals("String", response1);
    }

    @Test
    @DisplayName("Should test hashCode method")
    void testHashCode() {
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        ColombianIdResponse response2 = ColombianIdResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        assertEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    @DisplayName("Should test toString method")
    void testToString() {
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .build();
        
        String toString = response.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("123456789"));
        assertTrue(toString.contains("Juan"));
    }

    @Test
    @DisplayName("Should create AdditionalInfo with builder")
    void testAdditionalInfoBuilder() {
        ColombianIdResponse.AdditionalInfo additionalInfo = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP12345")
                .verificationCode("VC789")
                .build();
        
        assertNotNull(additionalInfo);
        assertEquals("900123456-7", additionalInfo.getNit());
        assertEquals("FP12345", additionalInfo.getFingerprint());
        assertEquals("VC789", additionalInfo.getVerificationCode());
    }

    @Test
    @DisplayName("Should set and get AdditionalInfo fields")
    void testAdditionalInfoGettersAndSetters() {
        ColombianIdResponse.AdditionalInfo additionalInfo = ColombianIdResponse.AdditionalInfo.builder().build();
        additionalInfo.setNit("800456789-1");
        additionalInfo.setFingerprint("FP67890");
        additionalInfo.setVerificationCode("VC456");
        
        assertEquals("800456789-1", additionalInfo.getNit());
        assertEquals("FP67890", additionalInfo.getFingerprint());
        assertEquals("VC456", additionalInfo.getVerificationCode());
    }

    @Test
    @DisplayName("Should test AdditionalInfo equals method")
    void testAdditionalInfoEquals() {
        ColombianIdResponse.AdditionalInfo info1 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .build();
        
        ColombianIdResponse.AdditionalInfo info2 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .build();
        
        ColombianIdResponse.AdditionalInfo info3 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("800456789-1")
                .build();
        
        assertEquals(info1, info2);
        assertNotEquals(info1, info3);
    }

    @Test
    @DisplayName("Should test AdditionalInfo hashCode method")
    void testAdditionalInfoHashCode() {
        ColombianIdResponse.AdditionalInfo info1 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .build();
        
        ColombianIdResponse.AdditionalInfo info2 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .build();
        
        assertEquals(info1.hashCode(), info2.hashCode());
    }

    @Test
    @DisplayName("Should test AdditionalInfo toString method")
    void testAdditionalInfoToString() {
        ColombianIdResponse.AdditionalInfo additionalInfo = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .build();
        
        String toString = additionalInfo.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("900123456-7"));
    }

    @Test
    @DisplayName("Should handle null values in builder")
    void testBuilderWithNulls() {
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber(null)
                .firstName(null)
                .build();
        
        assertNotNull(response);
        assertNull(response.getDocumentNumber());
        assertNull(response.getFirstName());
    }

    @Test
    @DisplayName("Should create complete response with additional info")
    void testCompleteResponse() {
        ColombianIdResponse.AdditionalInfo additionalInfo = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP12345")
                .verificationCode("VC789")
                .build();
        
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("123456789")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .fullName("Juan Carlos Pérez Gómez")
                .gender("M")
                .genderDescription("Masculino")
                .birthDate(LocalDate.of(1985, 3, 15))
                .bloodType("O+")
                .documentType("Cédula de Ciudadanía")
                .expeditionDate(LocalDate.of(2010, 5, 20))
                .expeditionPlace("11001")
                .birthPlace("76001")
                .additionalInfo(additionalInfo)
                .build();
        
        assertNotNull(response);
        assertEquals("123456789", response.getDocumentNumber());
        assertEquals("Juan Carlos Pérez Gómez", response.getFullName());
        assertNotNull(response.getAdditionalInfo());
        assertEquals("900123456-7", response.getAdditionalInfo().getNit());
    }

    @Test
    @DisplayName("Should handle empty strings")
    void testEmptyStrings() {
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("")
                .firstName("")
                .build();
        
        assertNotNull(response);
        assertEquals("", response.getDocumentNumber());
        assertEquals("", response.getFirstName());
    }
}
