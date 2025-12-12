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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser for Colombian Identity Card (Tarjeta de Identidad).
 * 
 * The Identity Card (TI) is the identification document for minors in Colombia.
 * Typical PDF417 structure:
 * - Starts with type indicator (can be "I", "TI" or similar)
 * - Followed by the document number
 * - Personal information
 */
@Slf4j
@Component
public class TarjetaIdentidadParser extends BaseDocumentParser {
    
    @Override
    public boolean canParse(String rawContent) {
        if (rawContent == null || rawContent.isEmpty()) {
            return false;
        }
        
        // Clean content of special characters and spaces
        String trimmed = rawContent.trim().replaceAll("[\\r\\n]+", "");
        
        log.debug("TarjetaIdentidadParser.canParse - Evaluating content: '{}' (length: {})", 
                  trimmed.length() > 50 ? trimmed.substring(0, 50) + "..." : trimmed, 
                  trimmed.length());
        
        // Detect if starts with "I" followed by numbers (typical TI format)
        // TI number can have between 6 and 11 digits
        if (trimmed.matches("^I\\d{6,11}.*") || trimmed.matches("(?s)^I\\d{6,11}.*")) {
            log.debug("Detected Identity Card pattern (I+numbers format)");
            return true;
        }
        
        // Detect if contains "TI" or "TARJETA" indicator
        String upper = trimmed.toUpperCase();
        if (upper.contains("TARJETA") || upper.contains(" TI ") || upper.startsWith("TI")) {
            log.debug("Detected Identity Card pattern (contains TI/TARJETA)");
            return true;
        }
        
        // Check if it's a NUIP (Personal Unique Identification Number)
        // which is the modern TI format - 10 or 11 digits
        if (trimmed.matches("^\\d{10,11}$") || trimmed.matches("^I?\\d{10,11}$")) {
            log.debug("Detected possible Identity Card NUIP");
            return true;
        }
        
        return false;
    }

    @Override
    public ColombianDocumentResponse parse(String rawContent) {
        log.debug("Parsing Identity Card. Length: {}", rawContent.length());
        
        try {
            String trimmed = rawContent.trim();
            Map<String, Object> additionalData = new HashMap<>();
            
            // Extract document number
            String documentNumber = extractDocumentNumber(trimmed);
            
            // Try to extract more information if available
            String firstName = null;
            String secondName = null;
            String firstSurname = null;
            String secondSurname = null;
            String fullName = null;
            String gender = null;
            String genderDescription = null;
            LocalDate birthDate = null;
            String bloodType = null;
            LocalDate expeditionDate = null;
            String expeditionPlace = null;
            
            // If content is longer, try to extract additional fields
            if (trimmed.length() > 20) {
                // Try different TI structures
                Map<String, String> extractedData = extractPersonalInfo(trimmed);
                
                firstName = extractedData.get(Constants.FIELD_FIRST_NAME);
                secondName = extractedData.get(Constants.FIELD_SECOND_NAME);
                firstSurname = extractedData.get(Constants.FIELD_FIRST_SURNAME);
                secondSurname = extractedData.get(Constants.FIELD_SECOND_SURNAME);
                gender = extractedData.get(Constants.FIELD_GENDER);
                genderDescription = gender != null ? parseGender(gender) : null;
                
                String birthDateStr = extractedData.get(Constants.FIELD_BIRTH_DATE);
                if (birthDateStr != null) {
                    birthDate = parseBirthDate(birthDateStr);
                }
                
                bloodType = extractedData.get(Constants.FIELD_BLOOD_TYPE);
                
                // Build full name if data is available
                fullName = buildFullName(firstName, secondName, firstSurname, secondSurname);
            }
            
            additionalData.put("documentFormat", "NUIP");
            additionalData.put("minorDocument", true);
            
            return ColombianDocumentResponse.builder()
                .documentType(DocumentType.TARJETA_IDENTIDAD)
                .documentTypeDescription(DocumentType.TARJETA_IDENTIDAD.getDescription())
                .documentNumber(documentNumber)
                .firstName(firstName)
                .secondName(secondName)
                .firstSurname(firstSurname)
                .secondSurname(secondSurname)
                .fullName(fullName)
                .gender(gender)
                .genderDescription(genderDescription)
                .birthDate(birthDate)
                .bloodType(bloodType)
                .expeditionDate(expeditionDate)
                .expeditionPlace(expeditionPlace)
                .nationality("Colombian")
                .additionalData(additionalData)
                .build();
                
        } catch (Exception e) {
            log.error(Constants.LOG_ERROR_PARSING_IDENTITY_CARD, e.getMessage());
            throw new BarcodeProcessingException(Constants.ERROR_PARSING_IDENTITY_CARD + e.getMessage(), e);
        }
    }

    @Override
    public DocumentType getDocumentType() {
        return DocumentType.TARJETA_IDENTIDAD;
    }

    @Override
    public int getPriority() {
        return 90; // High priority, after Citizenship ID
    }

    /**
     * Extracts the document number from raw content.
     * 
     * Typical Colombian TI structure:
     * - Position 0: "I" (type indicator)
     * - Positions 1-9: Internal code/date (e.g.: 358635889)
     * - Positions 10-19: 10-digit NUIP document number (e.g.: 1072665393)
     */
    private String extractDocumentNumber(String content) {
        log.debug("Extracting TI document number. Content: {}", 
                  content.length() > 30 ? content.substring(0, 30) + "..." : content);
        
        String cleaned = content;
        
        // If starts with "I", remove that prefix
        if (cleaned.startsWith("I") && cleaned.length() > 1 && Character.isDigit(cleaned.charAt(1))) {
            cleaned = cleaned.substring(1);
        }
        
        // TI has a 9-digit code followed by a 10-digit document number
        // Look specifically for a 10-digit number starting with 10 (typical NUIP)
        Matcher nuipMatcher = Pattern.compile("10\\d{8}").matcher(cleaned);
        if (nuipMatcher.find()) {
            String nuip = nuipMatcher.group();
            log.debug("NUIP found: {}", nuip);
            return nuip;
        }
        
        // If content has at least 19 digits after the "I",
        // NUIP is at positions 9-18 (after the 9-digit code)
        if (cleaned.length() >= 19 && cleaned.substring(0, 19).matches("\\d{19}")) {
            String nuip = cleaned.substring(9, 19);
            log.debug("NUIP extracted by position (9-19): {}", nuip);
            return nuip;
        }
        
        // Look for any 10-digit sequence
        Matcher tenDigitMatcher = Pattern.compile("\\d{10}").matcher(cleaned);
        if (tenDigitMatcher.find()) {
            // If there are multiple 10-digit sequences, look for the second (after internal code)
            String first = tenDigitMatcher.group();
            if (tenDigitMatcher.find()) {
                String second = tenDigitMatcher.group();
                log.debug("Second 10-digit sequence found: {}", second);
                return second;
            }
            // If there's only one, check if it looks like a valid NUIP
            log.debug("First 10-digit sequence: {}", first);
            return first;
        }
        
        // Fallback: look for any 8-11 digit sequence
        Matcher matcher = Pattern.compile("\\d{8,11}").matcher(cleaned);
        if (matcher.find()) {
            String number = matcher.group();
            log.debug("Number found (fallback): {}", number);
            return number;
        }
        
        log.warn(Constants.LOG_WARN_COULD_NOT_EXTRACT_TI_DOC_NUMBER);
        return null;
    }

    /**
     * Attempts to extract personal information from content.
     * Only extracts data if they appear to be valid names (minimum 3 characters, look like real names).
     */
    private Map<String, String> extractPersonalInfo(String content) {
        Map<String, String> data = new HashMap<>();
        
        // Only attempt to extract names if content has significant length
        if (content.length() < 50) {
            log.debug("Content too short to extract personal information: {} chars", content.length());
            return data;
        }
        
        // Extract and assign names
        java.util.List<String> possibleNames = extractPossibleNames(content);
        assignNames(data, possibleNames);
        
        // Extract gender, birth date, and blood type
        extractBiometricData(content, data);
        
        return data;
    }
    
    /**
     * Extracts possible names from content using pattern matching.
     */
    private java.util.List<String> extractPossibleNames(String content) {
        java.util.List<String> possibleNames = new java.util.ArrayList<>();
        Pattern namePattern = Pattern.compile("[A-ZÁÉÍÓÚÑ]{3,}");
        Matcher nameMatcher = namePattern.matcher(content);
        
        while (nameMatcher.find()) {
            String name = nameMatcher.group();
            if (isLikelyName(name)) {
                possibleNames.add(name);
            }
        }
        return possibleNames;
    }
    
    /**
     * Assigns found names to the data map.
     */
    private void assignNames(Map<String, String> data, java.util.List<String> possibleNames) {
        String[] fields = {
            Constants.FIELD_FIRST_SURNAME,
            Constants.FIELD_SECOND_SURNAME,
            Constants.FIELD_FIRST_NAME,
            Constants.FIELD_SECOND_NAME
        };
        
        for (int i = 0; i < fields.length && i < possibleNames.size(); i++) {
            data.put(fields[i], possibleNames.get(i));
        }
    }
    
    /**
     * Extracts biometric data (gender, birth date, blood type) from content.
     */
    private void extractBiometricData(String content, Map<String, String> data) {
        // Try specific pattern first: 0M20120421150010O
        if (extractFromSpecificPattern(content, data)) {
            return;
        }
        // Fallback extraction methods
        extractGenderFallback(content, data);
        extractBirthDateFallback(content, data);
        extractBloodTypeFallback(content, data);
    }
    
    /**
     * Extracts data from specific combined pattern.
     */
    private boolean extractFromSpecificPattern(String content, Map<String, String> data) {
        Pattern specificPattern = Pattern.compile(
            "\\d?([MF])((19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01]))(\\d*)([ABO]B?)?([+-])?"
        );
        Matcher matcher = specificPattern.matcher(content);
        
        if (!matcher.find()) {
            return false;
        }
        
        data.put(Constants.FIELD_GENDER, matcher.group(1));
        data.put(Constants.FIELD_BIRTH_DATE, matcher.group(2));
        log.debug("Specific pattern found - Gender: {}, Date: {}", matcher.group(1), matcher.group(2));
        
        extractBloodTypeFromMatcher(data, matcher.group(7), matcher.group(8));
        return true;
    }
    
    /**
     * Extracts blood type from matcher groups.
     */
    private void extractBloodTypeFromMatcher(Map<String, String> data, String bloodType, String rhSign) {
        if (bloodType != null && !bloodType.isEmpty()) {
            String fullBloodType = bloodType + (rhSign != null ? rhSign : Constants.RH_POSITIVE);
            data.put(Constants.FIELD_BLOOD_TYPE, fullBloodType);
            log.debug("Blood type found: {}", fullBloodType);
        }
    }
    
    /**
     * Extracts gender using fallback method.
     */
    private void extractGenderFallback(String content, Map<String, String> data) {
        if (!content.contains(Constants.GENDER_MALE_CODE) && !content.contains(Constants.GENDER_FEMALE_CODE)) {
            return;
        }
        
        Pattern genderPattern = Pattern.compile("(?:^|\\s|\\d)([MF])(?:\\s|\\d|$)");
        Matcher genderMatcher = genderPattern.matcher(content);
        if (genderMatcher.find()) {
            data.put(Constants.FIELD_GENDER, genderMatcher.group(1));
        }
    }
    
    /**
     * Extracts birth date using fallback method.
     */
    private void extractBirthDateFallback(String content, Map<String, String> data) {
        Pattern datePattern = Pattern.compile("(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])");
        Matcher dateMatcher = datePattern.matcher(content);
        if (dateMatcher.find()) {
            data.put(Constants.FIELD_BIRTH_DATE, dateMatcher.group());
            log.debug("Birth date found: {}", dateMatcher.group());
        }
    }
    
    /**
     * Extracts blood type using fallback method.
     */
    private void extractBloodTypeFallback(String content, Map<String, String> data) {
        Pattern bloodPattern = Pattern.compile("\\d([ABO]B?)([+-])?(?:\\s|$)|([ABO]B?)([+-])");
        Matcher bloodMatcher = bloodPattern.matcher(content);
        
        if (!bloodMatcher.find()) {
            return;
        }
        
        String blood = bloodMatcher.group(1) != null ? bloodMatcher.group(1) : bloodMatcher.group(3);
        String rh = bloodMatcher.group(2) != null ? bloodMatcher.group(2) : bloodMatcher.group(4);
        
        if (blood != null) {
            String fullBlood = blood + (rh != null ? rh : Constants.RH_POSITIVE);
            data.put(Constants.FIELD_BLOOD_TYPE, fullBlood);
            log.debug("Blood type found (fallback): {}", fullBlood);
        }
    }
}
