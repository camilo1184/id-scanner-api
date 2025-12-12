package com.api.idscanner.service.parser;

import com.api.idscanner.constants.Constants;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.util.regex.Pattern;

/**
 * Base abstract class for document parsers.
 * Contains common utility methods shared across all parsers.
 */
@Slf4j
public abstract class BaseDocumentParser implements DocumentParser {

    // Common date formats
    // For 2-digit years: years 00-49 are interpreted as 2000-2049, years 50-99 as 1950-1999
    protected static final DateTimeFormatter DATE_FORMAT_DDMMYY = new DateTimeFormatterBuilder()
            .appendPattern("ddMM")
            .appendValueReduced(ChronoField.YEAR, 2, 2, LocalDate.now().getYear() - 80)
            .toFormatter();
    
    protected static final DateTimeFormatter DATE_FORMAT_DDMMYYYY = DateTimeFormatter.ofPattern("ddMMyyyy");

    /**
     * Extracts a substring and trims whitespace.
     *
     * @param content the source string
     * @param start   start index (inclusive)
     * @param end     end index (exclusive)
     * @return trimmed substring or empty string if out of bounds
     */
    protected String extractAndTrim(String content, int start, int end) {
        if (content == null || start >= content.length()) {
            return Constants.EMPTY_STRING;
        }
        int safeEnd = Math.min(end, content.length());
        return content.substring(start, safeEnd).trim();
    }

    /**
     * Extracts a document number removing leading zeros.
     *
     * @param content the source string
     * @param start   start index (inclusive)
     * @param end     end index (exclusive)
     * @return document number without leading zeros
     */
    protected String extractDocumentNumber(String content, int start, int end) {
        String number = extractAndTrim(content, start, end);
        return number.replaceFirst(Constants.REGEX_LEADING_ZEROS, Constants.EMPTY_STRING);
    }

    /**
     * Parses gender code to description.
     *
     * @param code gender code (M/F)
     * @return gender description (Male/Female) or original code
     */
    protected String parseGender(String code) {
        if (code == null) {
            return null;
        }
        return switch (code.toUpperCase()) {
            case Constants.GENDER_MALE_CODE -> Constants.GENDER_MALE_DESCRIPTION;
            case Constants.GENDER_FEMALE_CODE -> Constants.GENDER_FEMALE_DESCRIPTION;
            default -> code;
        };
    }

    /**
     * Parses a date string with a given formatter.
     *
     * @param dateStr   date string to parse
     * @param formatter the DateTimeFormatter to use
     * @return parsed LocalDate or null if parsing fails
     */
    protected LocalDate parseDate(String dateStr, DateTimeFormatter formatter) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, formatter);
        } catch (DateTimeParseException e) {
            log.warn(Constants.LOG_WARN_COULD_NOT_PARSE_DATE, dateStr);
            return null;
        }
    }

    /**
     * Parses a birth date trying multiple formats (YYYYMMDD and DDMMYYYY).
     *
     * @param dateStr date string to parse
     * @return parsed LocalDate or null if parsing fails
     */
    protected LocalDate parseBirthDate(String dateStr) {
        if (dateStr == null || dateStr.length() < 8) {
            return null;
        }
        try {
            // Try YYYYMMDD format
            if (dateStr.startsWith("19") || dateStr.startsWith("20")) {
                return LocalDate.parse(dateStr.substring(0, 8), Constants.DATE_FORMAT_YYYYMMDD);
            }
            // Try DDMMYYYY format
            return LocalDate.parse(dateStr.substring(0, 8), DATE_FORMAT_DDMMYYYY);
        } catch (DateTimeParseException e) {
            log.warn(Constants.LOG_WARN_COULD_NOT_PARSE_BIRTH_DATE, dateStr);
            return null;
        }
    }

    /**
     * Builds a full name from individual name components.
     *
     * @param firstName     first name
     * @param secondName    second name (optional)
     * @param firstSurname  first surname
     * @param secondSurname second surname (optional)
     * @return full name string or null if all components are empty
     */
    protected String buildFullName(String firstName, String secondName,
                                   String firstSurname, String secondSurname) {
        StringBuilder fullName = new StringBuilder();

        appendIfNotEmpty(fullName, firstName, false);
        appendIfNotEmpty(fullName, secondName, true);
        appendIfNotEmpty(fullName, firstSurname, true);
        appendIfNotEmpty(fullName, secondSurname, true);

        String result = fullName.toString().trim();
        return result.isEmpty() ? null : result;
    }

    /**
     * Appends a value to StringBuilder if not empty.
     */
    private void appendIfNotEmpty(StringBuilder sb, String value, boolean addSpace) {
        if (value != null && !value.isEmpty()) {
            if (addSpace && !sb.isEmpty()) {
                sb.append(Constants.SPACE);
            }
            sb.append(value);
        }
    }

    /**
     * Checks if a string appears to be a real name.
     * Real names typically have vowels and are not just consonants.
     *
     * @param text text to check
     * @return true if it looks like a real name
     */
    // Precompiled pattern with CANON_EQ for proper Unicode character handling
    private static final Pattern VOWEL_PATTERN = Pattern.compile(".*[AEIOUÁÉÍÓÚ].*", Pattern.CANON_EQ);
    private static final Pattern CONSONANT_ONLY_PATTERN = Pattern.compile("^[BCDFGHJKLMNPQRSTVWXYZ]+$");

    protected boolean isLikelyName(String text) {
        if (text == null || text.length() < 3) {
            return false;
        }
        // A real name must have at least one vowel
        boolean hasVowel = VOWEL_PATTERN.matcher(text).matches();
        // Avoid typical codes that are only consonants
        boolean looksLikeCode = CONSONANT_ONLY_PATTERN.matcher(text).matches();
        return hasVowel && !looksLikeCode;
    }

    /**
     * Extracts blood type from content at a given position.
     *
     * @param content  the source string
     * @param startPos position to start searching
     * @return blood type string or null if not found
     */
    protected String extractBloodType(String content, int startPos) {
        if (content == null || content.length() <= startPos + 3) {
            return null;
        }

        String bloodSection = content.substring(startPos, Math.min(startPos + 10, content.length()));

        // Blood type patterns ordered by specificity
        String[] patterns = {"AB+", "AB-", "O+", "O-", "A+", "A-", "B+", "B-"};
        for (String pattern : patterns) {
            if (bloodSection.contains(pattern) ||
                bloodSection.contains(pattern.replace("+", " +").replace("-", " -"))) {
                return pattern;
            }
        }
        return null;
    }

    /**
     * Cleans a name string by fixing encoding issues and removing invalid characters.
     *
     * @param name the name to clean
     * @return cleaned name or null if empty
     */
    protected String cleanName(String name) {
        if (name == null) {
            return null;
        }

        String cleaned = name;

        // Fix common misencoded UTF-8 characters (ISO-8859-1 interpreted as UTF-8)
        // Pattern: Ã followed by another character represents Latin characters
        // MUÃOZ -> MUÑOZ
        cleaned = cleaned
                // Uppercase Ñ: can come as Ã' or Ã + special char
                .replace("Ã'", "Ñ")
                .replace("Ã\u0091", "Ñ")  // Ã + char 145
                .replace("Ã±", "ñ")
                // Uppercase accented vowels
                .replace("Ã\u0081", "Á")  // Á
                .replace("Ã\u0089", "É")  // É
                .replace("Ã\u008D", "Í")  // Í
                .replace("Ã\u0093", "Ó")  // Ó
                .replace("Ã\u009A", "Ú")  // Ú
                // Lowercase accented vowels
                .replace("Ã¡", "á")
                .replace("Ã©", "é")
                .replace("Ã­", "í")
                .replace("Ã³", "ó")
                .replace("Ãº", "ú")
                // Common junk characters
                .replace("Â", "")
                .replace("¿", "");
        // Fix common encoding issues with Ñ character
        cleaned = Pattern.compile("Ã(?=[BCDFGHJKLMNPQRSTVWXYZ])", Pattern.CANON_EQ).matcher(cleaned).replaceAll("Ñ");
        cleaned = Pattern.compile("Ã(?=[bcdfghjklmnpqrstvwxyz])", Pattern.CANON_EQ).matcher(cleaned).replaceAll("ñ");
        cleaned = Pattern.compile("Ã(?=\\s|$)", Pattern.CANON_EQ).matcher(cleaned).replaceAll("Ñ");
        
        // Specific case: ÃO -> ÑO (very common: MUÑOZ, PEÑALOZA, etc.)
        cleaned = cleaned.replace("ÃO", "ÑO");
        cleaned = cleaned.replace("Ão", "ño");
        // Remove control and non-printable characters
        cleaned = Pattern.compile("[\\x00-\\x1F\\x7F-\\x9F]").matcher(cleaned).replaceAll("");
        cleaned = Pattern.compile("\\s+").matcher(cleaned).replaceAll(" ");
        cleaned = cleaned.trim();

        // Remove any remaining loose Ã
        cleaned = cleaned.replace("Ã", "");

        return cleaned.isEmpty() ? null : cleaned;
    }
}
