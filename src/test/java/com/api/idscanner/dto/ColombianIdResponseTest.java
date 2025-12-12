package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ColombianIdResponse Tests")
class ColombianIdResponseTest {

    @Test
    @DisplayName("Builder should create response with all fields")
    void testBuilderAllFields() {
        LocalDate birthDate = LocalDate.of(1990, 5, 15);
        LocalDate expeditionDate = LocalDate.of(2010, 3, 20);
        
        ColombianIdResponse.AdditionalInfo additionalInfo = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP12345")
                .verificationCode("VC789")
                .build();
        
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("1234567890")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .fullName("Juan Carlos Pérez Gómez")
                .gender("M")
                .genderDescription("Male")
                .birthDate(birthDate)
                .bloodType("O+")
                .documentType("CC")
                .expeditionDate(expeditionDate)
                .expeditionPlace("11001")
                .birthPlace("11001")
                .additionalInfo(additionalInfo)
                .build();
        
        assertNotNull(response);
        assertEquals("1234567890", response.getDocumentNumber());
        assertEquals("Juan", response.getFirstName());
        assertEquals("Carlos", response.getSecondName());
        assertEquals("Pérez", response.getFirstSurname());
        assertEquals("Gómez", response.getSecondSurname());
        assertEquals("Juan Carlos Pérez Gómez", response.getFullName());
        assertEquals("M", response.getGender());
        assertEquals("Male", response.getGenderDescription());
        assertEquals(birthDate, response.getBirthDate());
        assertEquals("O+", response.getBloodType());
        assertEquals("CC", response.getDocumentType());
        assertEquals(expeditionDate, response.getExpeditionDate());
        assertEquals("11001", response.getExpeditionPlace());
        assertEquals("11001", response.getBirthPlace());
        assertNotNull(response.getAdditionalInfo());
        assertEquals("900123456-7", response.getAdditionalInfo().getNit());
        assertEquals("FP12345", response.getAdditionalInfo().getFingerprint());
        assertEquals("VC789", response.getAdditionalInfo().getVerificationCode());
    }

    @Test
    @DisplayName("Builder should create response with minimal fields")
    void testBuilderMinimalFields() {
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .build();
        
        assertNotNull(response);
        assertEquals("123", response.getDocumentNumber());
        assertEquals("Juan", response.getFirstName());
        assertNull(response.getSecondName());
        assertNull(response.getAdditionalInfo());
    }

    @Test
    @DisplayName("Equals and hashCode should work correctly")
    void testEqualsAndHashCode() {
        LocalDate birthDate = LocalDate.of(1990, 5, 15);
        
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("1234567890")
                .firstName("Juan")
                .birthDate(birthDate)
                .build();
        
        ColombianIdResponse response2 = ColombianIdResponse.builder()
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
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("1234567890")
                .firstName("Juan")
                .build();
        
        ColombianIdResponse response2 = ColombianIdResponse.builder()
                .documentNumber("9876543210")
                .firstName("Pedro")
                .build();
        
        assertNotEquals(response1, response2);
    }

    @Test
    @DisplayName("Equals should handle different field combinations")
    void testEqualsFieldCombinations() {
        ColombianIdResponse base = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .build();
        
        // Different firstName
        ColombianIdResponse diff1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Pedro")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .build();
        assertNotEquals(base, diff1);
        
        // Different secondName
        ColombianIdResponse diff2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .secondName("Luis")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .build();
        assertNotEquals(base, diff2);
        
        // Different surnames
        ColombianIdResponse diff3 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("López")
                .secondSurname("García")
                .build();
        assertNotEquals(base, diff3);
        
        // Different document number
        ColombianIdResponse diff4 = ColombianIdResponse.builder()
                .documentNumber("999")
                .firstName("Juan")
                .secondName("Carlos")
                .firstSurname("Pérez")
                .secondSurname("Gómez")
                .build();
        assertNotEquals(base, diff4);
    }

    @Test
    @DisplayName("Equals should handle date fields")
    void testEqualsDateFields() {
        LocalDate birthDate = LocalDate.of(1990, 1, 1);
        LocalDate expeditionDate = LocalDate.of(2010, 1, 1);
        
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .birthDate(birthDate)
                .expeditionDate(expeditionDate)
                .build();
        
        ColombianIdResponse response2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .birthDate(birthDate)
                .expeditionDate(expeditionDate)
                .build();
        
        assertEquals(response1, response2);
        
        // Different birthDate
        ColombianIdResponse diff1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .birthDate(LocalDate.of(1995, 1, 1))
                .expeditionDate(expeditionDate)
                .build();
        assertNotEquals(response1, diff1);
        
        // Different expeditionDate
        ColombianIdResponse diff2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .birthDate(birthDate)
                .expeditionDate(LocalDate.of(2015, 1, 1))
                .build();
        assertNotEquals(response1, diff2);
    }

    @Test
    @DisplayName("Equals should handle AdditionalInfo")
    void testEqualsAdditionalInfo() {
        ColombianIdResponse.AdditionalInfo info1 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP12345")
                .verificationCode("VC789")
                .build();
        
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .additionalInfo(info1)
                .build();
        
        ColombianIdResponse response2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .additionalInfo(info1)
                .build();
        
        assertEquals(response1, response2);
        
        // Different additionalInfo
        ColombianIdResponse.AdditionalInfo info2 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900999999-9")
                .fingerprint("FP99999")
                .verificationCode("VC999")
                .build();
        
        ColombianIdResponse diff = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .additionalInfo(info2)
                .build();
        
        assertNotEquals(response1, diff);
    }

    @Test
    @DisplayName("Equals should handle null and self comparison")
    void testEqualsNullAndSelf() {
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .build();
        
        assertEquals(response, response);
        assertNotNull(response);
    }

    @Test
    @DisplayName("ToString should contain key fields")
    void testToString() {
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("1234567890")
                .firstName("Juan")
                .firstSurname("Pérez")
                .build();
        
        String toString = response.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("1234567890"));
        assertTrue(toString.contains("Juan"));
        assertTrue(toString.contains("Pérez"));
    }

    @Test
    @DisplayName("AdditionalInfo equals should work correctly")
    void testAdditionalInfoEquals() {
        ColombianIdResponse.AdditionalInfo info1 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP12345")
                .verificationCode("VC789")
                .build();
        
        ColombianIdResponse.AdditionalInfo info2 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP12345")
                .verificationCode("VC789")
                .build();
        
        assertEquals(info1, info2);
        assertEquals(info1.hashCode(), info2.hashCode());
        
        ColombianIdResponse.AdditionalInfo different = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900999999-9")
                .fingerprint("FP12345")
                .verificationCode("VC789")
                .build();
        
        assertNotEquals(info1, different);
    }

    @Test
    @DisplayName("CanEqual should work correctly")
    void testCanEqual() {
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .build();
        
        assertTrue(response.canEqual(response));
        assertTrue(response.canEqual(ColombianIdResponse.builder().documentNumber("456").build()));
        assertFalse(response.canEqual(new Object()));
        assertFalse(response.canEqual(null));
    }

    @Test
    @DisplayName("Equals should handle gender fields")
    void testEqualsGenderFields() {
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .gender("M")
                .genderDescription("Male")
                .build();
        
        ColombianIdResponse response2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .gender("M")
                .genderDescription("Male")
                .build();
        
        assertEquals(response1, response2);
        
        // Different gender
        ColombianIdResponse diff1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .gender("F")
                .genderDescription("Male")
                .build();
        assertNotEquals(response1, diff1);
        
        // Different genderDescription
        ColombianIdResponse diff2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .gender("M")
                .genderDescription("Masculino")
                .build();
        assertNotEquals(response1, diff2);
    }

    @Test
    @DisplayName("Equals should handle blood type and document type")
    void testEqualsTypeFields() {
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .bloodType("O+")
                .documentType("CC")
                .build();
        
        ColombianIdResponse response2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .bloodType("O+")
                .documentType("CC")
                .build();
        
        assertEquals(response1, response2);
        
        // Different blood type
        ColombianIdResponse diff1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .bloodType("A+")
                .documentType("CC")
                .build();
        assertNotEquals(response1, diff1);
        
        // Different document type
        ColombianIdResponse diff2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .bloodType("O+")
                .documentType("CE")
                .build();
        assertNotEquals(response1, diff2);
    }

    @Test
    @DisplayName("Equals should handle place fields")
    void testEqualsPlaceFields() {
        ColombianIdResponse response1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .birthPlace("Bogotá")
                .expeditionPlace("Bogotá")
                .build();
        
        ColombianIdResponse response2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .birthPlace("Bogotá")
                .expeditionPlace("Bogotá")
                .build();
        
        assertEquals(response1, response2);
        
        // Different birthPlace
        ColombianIdResponse diff1 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .birthPlace("Medellín")
                .expeditionPlace("Bogotá")
                .build();
        assertNotEquals(response1, diff1);
        
        // Different expeditionPlace
        ColombianIdResponse diff2 = ColombianIdResponse.builder()
                .documentNumber("123")
                .firstName("Juan")
                .birthPlace("Bogotá")
                .expeditionPlace("Cali")
                .build();
        assertNotEquals(response1, diff2);
    }

    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValues() {
        ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber(null)
                .firstName(null)
                .additionalInfo(null)
                .build();
        
        assertNotNull(response);
        assertNull(response.getDocumentNumber());
        assertNull(response.getFirstName());
        assertNull(response.getAdditionalInfo());
    }

    @Test
    @DisplayName("AdditionalInfo should handle all fields")
    void testAdditionalInfoAllFields() {
        ColombianIdResponse.AdditionalInfo info = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP123456789")
                .verificationCode("VC123")
                .build();
        
        assertNotNull(info);
        assertEquals("900123456-7", info.getNit());
        assertEquals("FP123456789", info.getFingerprint());
        assertEquals("VC123", info.getVerificationCode());
    }

    @Test
    @DisplayName("AdditionalInfo equals should handle different combinations")
    void testAdditionalInfoEqualsCombinations() {
        ColombianIdResponse.AdditionalInfo base = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP12345")
                .verificationCode("VC789")
                .build();
        
        // Different nit
        ColombianIdResponse.AdditionalInfo diff1 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900999999-9")
                .fingerprint("FP12345")
                .verificationCode("VC789")
                .build();
        assertNotEquals(base, diff1);
        
        // Different fingerprint
        ColombianIdResponse.AdditionalInfo diff2 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP99999")
                .verificationCode("VC789")
                .build();
        assertNotEquals(base, diff2);
        
        // Different verificationCode
        ColombianIdResponse.AdditionalInfo diff3 = ColombianIdResponse.AdditionalInfo.builder()
                .nit("900123456-7")
                .fingerprint("FP12345")
                .verificationCode("VC999")
                .build();
        assertNotEquals(base, diff3);
    }
}
