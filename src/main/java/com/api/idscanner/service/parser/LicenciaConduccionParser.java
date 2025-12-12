package com.api.idscanner.service.parser;

import com.api.idscanner.constants.Constants;
import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import com.api.idscanner.exception.BarcodeProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser for Colombian Driver's License (Licencia de Conducción).
 * 
 * Detected QR/PDF417 code structure:
 * - Positions 0-12: Document number (with leading zeros)
 * - Positions 13+: License categories (B1, C1, etc.)
 * - Followed by: Surnames and names in fixed-width fields (approx 25 characters each)
 * 
 * Example: "0000003146830B1 C1           C MUNOZ                    LOVERA                   CAMILO"
 */
@Slf4j
@Component
public class LicenciaConduccionParser extends BaseDocumentParser {

    private static final Pattern CATEGORY_PATTERN = Pattern.compile("([ABC][123])");
    
    @Override
    public boolean canParse(String rawContent) {
        if (rawContent == null || rawContent.length() < 30) {
            return false;
        }
        
        log.debug("LicenciaConduccionParser.canParse evaluating: '{}'", 
                  rawContent.length() > 60 ? rawContent.substring(0, 60) + "..." : rawContent);
        
        int digitCount = countLeadingDigits(rawContent);
        log.debug("Digits at start: {}", digitCount);
        
        if (digitCount < 7) {
            log.debug("Does not start with enough digits (found: {})", digitCount);
            return false;
        }
        
        int categoryCount = countValidCategories(rawContent.toUpperCase());
        log.debug("Categories found: {}", categoryCount);
        
        if (categoryCount >= 1) {
            log.debug("Detected driver's license with {} categories", categoryCount);
            return true;
        }
        
        return false;
    }
    
    /**
     * Counts leading digits in the content.
     */
    private int countLeadingDigits(String content) {
        int digitCount = 0;
        int maxCheck = Math.min(content.length(), 20);
        for (int i = 0; i < maxCheck; i++) {
            if (Character.isDigit(content.charAt(i))) {
                digitCount++;
            } else {
                break;
            }
        }
        return digitCount;
    }
    
    /**
     * Counts valid license categories found in content.
     */
    private int countValidCategories(String upperContent) {
        int categoryCount = 0;
        for (String cat : Constants.getValidLicenseCategories()) {
            if (isValidCategoryMatch(upperContent, cat)) {
                categoryCount++;
                log.debug("Category {} found", cat);
            }
        }
        return categoryCount;
    }
    
    /**
     * Checks if a category is validly matched in content.
     */
    private boolean isValidCategoryMatch(String upperContent, String category) {
        int idx = upperContent.indexOf(category);
        if (idx < 0) {
            return false;
        }
        int afterIdx = idx + 2;
        return afterIdx >= upperContent.length() || !Character.isDigit(upperContent.charAt(afterIdx));
    }

    @Override
    public ColombianDocumentResponse parse(String rawContent) {
        log.info("Parsing Driver's License. Length: {}", rawContent.length());
        log.debug("Raw content: {}", rawContent.length() > 100 ? rawContent.substring(0, 100) + "..." : rawContent);
        
        try {
            Map<String, Object> additionalData = new HashMap<>();
            
            // Extract document number (first digits)
            String documentNumber = extractDocumentNumber(rawContent);
            log.debug("Document number extracted: {}", documentNumber);
            
            // Extract categories
            String categories = extractCategories(rawContent);
            log.debug("Categories extracted: {}", categories);
            
            // Extract names - search after categories
            Map<String, String> nameData = extractNames(rawContent);
            String firstSurname = nameData.get(Constants.FIELD_FIRST_SURNAME);
            String secondSurname = nameData.get(Constants.FIELD_SECOND_SURNAME);
            String firstName = nameData.get(Constants.FIELD_FIRST_NAME);
            String secondName = nameData.get(Constants.FIELD_SECOND_NAME);
            
            log.debug("Names extracted - Surname1: {}, Surname2: {}, Name1: {}, Name2: {}",
                     firstSurname, secondSurname, firstName, secondName);
            
            // Build full name
            String fullName = buildFullName(firstName, secondName, firstSurname, secondSurname);
            
            // License information
            ColombianDocumentResponse.LicenseInfo licenseInfo = ColombianDocumentResponse.LicenseInfo.builder()
                .category(categories)
                .serviceType(extractServiceType(rawContent))
                .build();
            
            additionalData.put(Constants.FIELD_RAW_CATEGORIES, categories);
            
            return ColombianDocumentResponse.builder()
                .documentType(DocumentType.LICENCIA_CONDUCCION)
                .documentTypeDescription(DocumentType.LICENCIA_CONDUCCION.getDescription())
                .documentNumber(documentNumber)
                .firstName(firstName)
                .secondName(secondName)
                .firstSurname(firstSurname)
                .secondSurname(secondSurname)
                .fullName(fullName)
                .licenseInfo(licenseInfo)
                .additionalData(additionalData)
                .build();
                
        } catch (Exception e) {
            log.error(Constants.LOG_ERROR_PARSING_DRIVERS_LICENSE, e.getMessage());
            throw new BarcodeProcessingException(Constants.ERROR_PARSING_DRIVERS_LICENSE + e.getMessage(), e);
        }
    }

    @Override
    public DocumentType getDocumentType() {
        return DocumentType.LICENCIA_CONDUCCION;
    }

    @Override
    public int getPriority() {
        return 80;
    }

    /**
     * Extracts the document number from the license.
     * The number is at the start and may have leading zeros.
     */
    private String extractDocumentNumber(String rawContent) {
        // Document number is at the start, extract consecutive digits
        Matcher matcher = Pattern.compile("^(\\d+)").matcher(rawContent);
        if (matcher.find()) {
            String number = matcher.group(1);
            // Remove leading zeros but keep the complete number
            return number.replaceFirst(Constants.REGEX_LEADING_ZEROS, Constants.EMPTY_STRING);
        }
        return null;
    }

    /**
     * Extracts license categories.
     */
    private String extractCategories(String rawContent) {
        StringBuilder categories = new StringBuilder();
        Matcher matcher = CATEGORY_PATTERN.matcher(rawContent.toUpperCase());
        
        while (matcher.find()) {
            if (!categories.isEmpty()) {
                categories.append(", ");
            }
            categories.append(matcher.group(1));
        }
        
        return !categories.isEmpty() ? categories.toString() : null;
    }

    /**
     * Extracts names and surnames from content.
     * 
     * Detected rawContent structure for license:
     * - Positions 0-12: Document number (13 digits with leading zeros)
     * - Positions 13-15: Category 1 (e.g.: "B1 ")
     * - Positions 16-28: Category 2 and spaces (e.g.: "C1           ")
     * - Position 29: Indicator (e.g.: "C")
     * - Positions 30+: Names in ~25 character fields each
     *   - Field 1: First Surname
     *   - Field 2: Second Surname  
     *   - Field 3: First Name
     *   - Field 4: Second Name (optional)
     */
    private Map<String, String> extractNames(String rawContent) {
        Map<String, String> names = new HashMap<>();
        
        log.debug("Extracting names from license. Raw length: {}", rawContent.length());
        
        // Strategy 1: Try to extract by fixed positions if content is long enough
        if (rawContent.length() >= 80) {
            names = extractNamesByPosition(rawContent);
        }
        
        // Strategy 2 (fallback): Look for words that look like names
        if (names.isEmpty()) {
            names = extractNamesByPattern(rawContent);
        }
        
        log.debug("Names extracted: {}", names);
        return names;
    }
    
    /**
     * Extracts names by fixed field positions.
     */
    private Map<String, String> extractNamesByPosition(String rawContent) {
        Map<String, String> names = new HashMap<>();
        
        int nameStartPos = findNameStartPosition(rawContent);
        log.debug("Name start position: {}", nameStartPos);
        
        if (nameStartPos <= 0 || nameStartPos >= rawContent.length() - 20) {
            return names;
        }
        
        String nameSection = rawContent.substring(nameStartPos);
        log.debug("Name section: '{}'", nameSection.length() > 100 ? nameSection.substring(0, 100) + "..." : nameSection);
        
        int fieldWidth = 25;
        extractFieldIfPresent(names, nameSection, 0, fieldWidth, Constants.FIELD_FIRST_SURNAME);
        extractFieldIfPresent(names, nameSection, fieldWidth, fieldWidth, Constants.FIELD_SECOND_SURNAME);
        extractFieldIfPresent(names, nameSection, fieldWidth * 2, fieldWidth, Constants.FIELD_FIRST_NAME);
        extractFieldIfPresent(names, nameSection, fieldWidth * 3, fieldWidth, Constants.FIELD_SECOND_NAME);
        
        return names;
    }
    
    /**
     * Extracts a field if present and puts it in the map.
     */
    private void extractFieldIfPresent(Map<String, String> names, String section, int start, int width, String fieldKey) {
        if (section.length() >= start + width) {
            String field = extractField(section, start, width);
            if (field != null) {
                names.put(fieldKey, field);
            }
        }
    }
    
    /**
     * Extracts names by pattern matching.
     */
    private Map<String, String> extractNamesByPattern(String rawContent) {
        Map<String, String> names = new HashMap<>();
        Pattern namePattern = Pattern.compile("[A-ZÁÉÍÓÚÑ]{3,}");
        Matcher matcher = namePattern.matcher(rawContent);
        
        java.util.List<String> foundNames = new java.util.ArrayList<>();
        while (matcher.find()) {
            String name = cleanName(matcher.group());
            if (!isCategory(name) && isValidName(name)) {
                foundNames.add(name);
            }
        }
        
        log.debug("Names found (fallback): {}", foundNames);
        
        assignFoundNames(names, foundNames);
        return names;
    }
    
    /**
     * Assigns found names to the appropriate fields.
     */
    private void assignFoundNames(Map<String, String> names, java.util.List<String> foundNames) {
        if (!foundNames.isEmpty()) names.put(Constants.FIELD_FIRST_SURNAME, foundNames.get(0));
        if (foundNames.size() >= 2) names.put(Constants.FIELD_SECOND_SURNAME, foundNames.get(1));
        if (foundNames.size() >= 3) names.put(Constants.FIELD_FIRST_NAME, foundNames.get(2));
        if (foundNames.size() >= 4) names.put(Constants.FIELD_SECOND_NAME, foundNames.get(3));
    }
    
    /**
     * Finds the position where names start.
     * Looks after license categories.
     */
    private int findNameStartPosition(String rawContent) {
        // Look for pattern: digits + categories + indicator
        // Indicator is usually a single letter before names
        Matcher matcher = Pattern.compile("^\\d+[ABC][123].*?\\s([A-Z])\\s").matcher(rawContent);
        if (matcher.find()) {
            return matcher.end();
        }
        
        // Alternative: look for sequence of spaces after categories
        matcher = Pattern.compile("\\d+[ABC][123]\\s+[ABC][123]?\\s+[A-Z]\\s+").matcher(rawContent);
        if (matcher.find()) {
            return matcher.end();
        }
        
        // Fallback: approximate position after number and categories
        // Typically: 13 digits + categories (~17 chars) = ~30
        return 30;
    }
    
    /**
     * Extracts a fixed-width field and cleans it.
     */
    private String extractField(String content, int start, int width) {
        if (start >= content.length()) return null;
        
        int end = Math.min(start + width, content.length());
        String field = content.substring(start, end).trim();
        
        // Clean special and poorly encoded characters
        field = cleanName(field);
        
        // Verify it's a valid name
        if (!isValidName(field)) {
            return null;
        }
        
        return field;
    }
    
    /**
     * Checks if a string looks like a valid name.
     */
    private boolean isValidName(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        
        // Debe tener al menos 2 caracteres
        if (name.length() < 2) {
            return false;
        }
        
        // No debe contener patrones de datos binarios/imagen (JFIF, etc.)
        if (name.contains("JFIF") || name.contains("Exif") || name.contains("PNG") || 
            name.contains("GIF") || name.contains("BMP") || name.contains("```")) {
            return false;
        }
        
        // No debe empezar con número
        if (Character.isDigit(name.charAt(0))) {
            return false;
        }
        
        // Debe contener al menos una vocal (los nombres reales tienen vocales)
        if (!name.matches(".*[AEIOUÁÉÍÓÚaeiouáéíóú].*")) {
            return false;
        }
        
        // No debe ser mayormente caracteres especiales o repetidos
        long letterCount = name.chars().filter(Character::isLetter).count();
        if (letterCount < name.length() / 2) {
            return false;
        }
        
        // Verificar que no sea un patrón repetitivo (como ÑÑÑÑ)
        if (name.length() >= 3) {
            char first = name.charAt(0);
            boolean allSame = name.chars().allMatch(c -> c == first);
            if (allSame) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Checks if a string is a license category.
     */
    private boolean isCategory(String text) {
        if (text == null || text.length() != 2) return false;
        for (String cat : Constants.getValidLicenseCategories()) {
            if (cat.equalsIgnoreCase(text)) return true;
        }
        return false;
    }

    /**
     * Extracts service type if available.
     */
    private String extractServiceType(String rawContent) {
        String upper = rawContent.toUpperCase();
        if (upper.contains("PUBLICO") || upper.contains("PÚBLICO")) {
            return "Public Service";
        } else if (upper.contains("PARTICULAR")) {
            return "Private Service";
        }
        return null;
    }
}
