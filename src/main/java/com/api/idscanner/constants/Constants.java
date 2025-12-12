package com.api.idscanner.constants;

import java.time.format.DateTimeFormatter;

/**
 * Global constants for the Barcode Reader API.
 * This class centralizes all string literals and constants to avoid duplication
 * and facilitate maintenance.
 */
public final class Constants {

    private Constants() {
        // Prevent instantiation
    }

    // ========== Date Formats ==========
    public static final String DATE_PATTERN_YYYYMMDD = "yyyyMMdd";
    public static final DateTimeFormatter DATE_FORMAT_YYYYMMDD = DateTimeFormatter.ofPattern(DATE_PATTERN_YYYYMMDD);

    // ========== Field Names (Map Keys) ==========
    public static final String FIELD_FIRST_NAME = "firstName";
    public static final String FIELD_SECOND_NAME = "secondName";
    public static final String FIELD_FIRST_SURNAME = "firstSurname";
    public static final String FIELD_SECOND_SURNAME = "secondSurname";
    public static final String FIELD_DOCUMENT_NUMBER = "documentNumber";
    public static final String FIELD_BIRTH_DATE = "birthDate";
    public static final String FIELD_BLOOD_TYPE = "bloodType";
    public static final String FIELD_GENDER = "gender";
    public static final String FIELD_RAW_CATEGORIES = "rawCategories";
    public static final String FIELD_TYPE = "type";
    public static final String FIELD_VALUE = "value";
    public static final String FIELD_COUNTRY = "country";
    public static final String FIELD_MANUFACTURER = "manufacturer";
    public static final String FIELD_PRODUCT = "product";
    public static final String FIELD_CHECK_DIGIT = "checkDigit";
    public static final String FIELD_ALPHANUMERIC = "alphanumeric";
    public static final String FIELD_IS_2D = "is2D";
    public static final String FIELD_NUMBER_SYSTEM = "numberSystem";
    public static final String FIELD_NUMERIC_ONLY = "numericOnly";
    public static final String FIELD_USAGE = "usage";

    // ========== Gender Values ==========
    public static final String GENDER_MALE_CODE = "M";
    public static final String GENDER_FEMALE_CODE = "F";
    public static final String GENDER_MALE_DESCRIPTION = "Male";
    public static final String GENDER_FEMALE_DESCRIPTION = "Female";

    // ========== Error Messages ==========
    public static final String ERROR_COULD_NOT_READ_IMAGE = "Could not read image. Unsupported format.";
    public static final String ERROR_COULD_NOT_READ_IMAGE_URL = "Could not read image from URL.";
    public static final String ERROR_COULD_NOT_DECODE_BASE64 = "Could not decode Base64 image.";
    public static final String ERROR_PROCESSING_IMAGE_FILE = "Error processing image file: ";
    public static final String ERROR_GETTING_IMAGE_URL = "Error getting image from URL: ";
    public static final String ERROR_INVALID_BASE64 = "Invalid Base64 format: ";
    public static final String ERROR_PROCESSING_BASE64 = "Error processing Base64 image: ";
    public static final String ERROR_GENERATING_BARCODE = "Error generating barcode: ";
    public static final String ERROR_PROCESSING_IMAGE = "Error processing image: ";
    public static final String ERROR_PARSING_CITIZENSHIP_ID = "Error parsing citizenship ID: ";
    public static final String ERROR_PARSING_IDENTITY_CARD = "Error parsing Identity Card: ";
    public static final String ERROR_PARSING_DRIVERS_LICENSE = "Error parsing driver's license: ";
    public static final String ERROR_PARSING_FOREIGNER_ID = "Error parsing foreigner ID: ";
    public static final String ERROR_PROCESSING_ID_CARD = "Error processing ID card information: ";
    public static final String ERROR_COULD_NOT_IDENTIFY_DOCUMENT = "Could not identify document type. ";

    // ========== Log Messages ==========
    public static final String LOG_ERROR_READING_IMAGE_FILE = "Error reading image file";
    public static final String LOG_ERROR_READING_IMAGE_URL = "Error reading image from URL";
    public static final String LOG_ERROR_DECODING_BASE64 = "Error decoding Base64";
    public static final String LOG_ERROR_PROCESSING_BASE64_IMAGE = "Error processing Base64 image";
    public static final String LOG_ERROR_GENERATING_BARCODE = "Error generating barcode";
    public static final String LOG_ERROR_WRITING_BARCODE_IMAGE = "Error writing barcode image";
    public static final String LOG_ERROR_PARSING_COLOMBIAN_ID = "Error parsing Colombian ID card: {}";
    public static final String LOG_ERROR_PARSING_CITIZENSHIP_ID = "Error parsing citizenship ID: {}";
    public static final String LOG_ERROR_PARSING_IDENTITY_CARD = "Error parsing Identity Card: {}";
    public static final String LOG_ERROR_PARSING_DRIVERS_LICENSE = "Error parsing driver's license: {}";
    public static final String LOG_ERROR_PARSING_FOREIGNER_ID = "Error parsing foreigner ID: {}";
    public static final String LOG_WARN_COULD_NOT_PARSE_DATE = "Could not parse date: {}";
    public static final String LOG_WARN_COULD_NOT_PARSE_BIRTH_DATE = "Could not parse birth date: {}";
    public static final String LOG_WARN_COULD_NOT_PARSE_EXPEDITION_DATE = "Could not parse expedition date: {}";
    public static final String LOG_WARN_COULD_NOT_EXTRACT_TI_DOC_NUMBER = "Could not extract TI document number";

    // ========== Regex Patterns ==========
    public static final String REGEX_LEADING_ZEROS = "^0+(?!$)";
    public static final String REGEX_DIGITS_ONLY = "\\d+";
    public static final String REGEX_EIGHT_DIGITS = "\\d{8}";
    public static final String REGEX_MULTIPLE_SPACES = "\\s+";

    // ========== Driver's License Categories ==========
    private static final String[] LICENSE_CATEGORIES = {"A1", "A2", "B1", "B2", "B3", "C1", "C2", "C3"};
    
    /**
     * Returns a copy of the valid license categories array to prevent modification.
     * @return copy of valid license categories
     */
    public static String[] getValidLicenseCategories() {
        return LICENSE_CATEGORIES.clone();
    }

    // ========== Miscellaneous ==========
    public static final String EMPTY_STRING = "";
    public static final String SPACE = " ";
    public static final String RH_POSITIVE = "+";
    public static final String RH_NEGATIVE = "-";

    // ========== Country Names ==========
    public static final String COUNTRY_USA_CANADA = "USA & Canada";
}
