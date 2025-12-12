package com.api.idscanner.service.parser;

import com.api.idscanner.constants.Constants;
import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import com.api.idscanner.exception.BarcodeProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Parser for Colombian Citizenship ID (Cédula de Ciudadanía).
 * 
 * PDF417 structure (based on real data analysis):
 * 
 * Example: 020316104302A         021074178292      157821120003146830MUNOZ                  LOVERA                 CAMILO                 ERNESTO                0M19810317015001O+ 2
 * 
 * Identified positions:
 * - 0-6: Expedition date (DDMMYY) -> "020316" = 02/03/2016
 * - 6-10: Expedition place code -> "1043"
 * - 10-12: Document type -> "02" = Citizenship ID
 * - 12-48: NIT and complementary data
 * - 48-58: ID number (10 digits, with leading zeros)
 * - 58-81: First surname (23 characters)
 * - 81-104: Second surname (23 characters)  
 * - 104-127: First name (23 characters)
 * - 127-150: Second name (23 characters)
 * - 150-151: Additional code
 * - 151-152: Gender (M/F)
 * - 152-160: Birth date (YYYYMMDD)
 * - 160-166: Birth place code
 * - 166+: Blood type (RH)
 */
@Slf4j
@Component
public class CedulaCiudadaniaParser extends BaseDocumentParser {
    
    // Minimum length for a valid citizenship ID
    private static final int MIN_LENGTH = 160;
    
    @Override
    public boolean canParse(String rawContent) {
        if (rawContent == null || rawContent.length() < MIN_LENGTH) {
            return false;
        }
        
        // Verify typical Colombian citizenship ID patterns
        // Content must have date structure at start and names at specific positions
        try {
            // Verify that name positions contain alphabetic characters
            String possibleSurname = rawContent.substring(58, Math.min(81, rawContent.length())).trim();
            String possibleName = rawContent.substring(104, Math.min(127, rawContent.length())).trim();
            
            // Names must contain at least some letters
            boolean hasNames = possibleSurname.matches(".*[A-ZÁÉÍÓÚÑ]+.*") &&
                              possibleName.matches(".*[A-ZÁÉÍÓÚÑ]+.*");
            
            // Verify birth date format at position 152-160
            String birthDateStr = rawContent.substring(152, Math.min(160, rawContent.length()));
            boolean validBirthDate = birthDateStr.matches("\\d{8}");
            
            return hasNames && validBirthDate;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public ColombianDocumentResponse parse(String rawContent) {
        log.info("Parsing Citizenship ID. Length: {}", rawContent.length());
        
        try {
            // Extract all fields
            String expeditionDateStr = extractAndTrim(rawContent, 0, 6);
            String expeditionPlaceCode = extractAndTrim(rawContent, 6, 10);
            String documentNumber = extractDocumentNumber(rawContent, 48, 58);
            String firstSurname = extractAndTrim(rawContent, 58, 81);
            String secondSurname = extractAndTrim(rawContent, 81, 104);
            String firstName = extractAndTrim(rawContent, 104, 127);
            String secondName = extractAndTrim(rawContent, 127, 150);
            String genderCode = extractAndTrim(rawContent, 151, 152);
            String birthDateStr = extractAndTrim(rawContent, 152, 160);
            String birthPlaceCode = extractAndTrim(rawContent, 160, 166);
            String bloodType = extractBloodType(rawContent, 166);
            
            // Parse dates
            LocalDate expeditionDate = parseDate(expeditionDateStr, DATE_FORMAT_DDMMYY);
            LocalDate birthDate = parseDate(birthDateStr, Constants.DATE_FORMAT_YYYYMMDD);
            
            // Build full name
            String fullName = buildFullName(firstName, secondName, firstSurname, secondSurname);
            
            // Additional data
            Map<String, Object> additionalData = new HashMap<>();
            String complementaryData = extractAndTrim(rawContent, 10, 48);
            if (!complementaryData.isEmpty()) {
                additionalData.put("nit", complementaryData);
            }
            additionalData.put("verificationCode", expeditionDateStr + expeditionPlaceCode);
            
            return ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_CIUDADANIA)
                .documentTypeDescription(DocumentType.CEDULA_CIUDADANIA.getDescription())
                .documentNumber(documentNumber)
                .firstName(firstName)
                .secondName(secondName.isEmpty() ? null : secondName)
                .firstSurname(firstSurname)
                .secondSurname(secondSurname.isEmpty() ? null : secondSurname)
                .fullName(fullName)
                .gender(genderCode)
                .genderDescription(parseGender(genderCode))
                .birthDate(birthDate)
                .birthPlace(birthPlaceCode)
                .bloodType(bloodType)
                .expeditionDate(expeditionDate)
                .expeditionPlace(expeditionPlaceCode)
                .nationality("Colombian")
                .additionalData(additionalData)
                .build();
                
        } catch (Exception e) {
            log.error(Constants.LOG_ERROR_PARSING_CITIZENSHIP_ID, e.getMessage());
            throw new BarcodeProcessingException(Constants.ERROR_PARSING_CITIZENSHIP_ID + e.getMessage(), e);
        }
    }

    @Override
    public DocumentType getDocumentType() {
        return DocumentType.CEDULA_CIUDADANIA;
    }

    @Override
    public int getPriority() {
        return 100; // High priority
    }
}
