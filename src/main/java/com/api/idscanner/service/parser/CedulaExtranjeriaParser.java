package com.api.idscanner.service.parser;

import com.api.idscanner.constants.Constants;
import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import com.api.idscanner.exception.BarcodeProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Parser for Colombian Foreigner ID (Cédula de Extranjería).
 */
@Slf4j
@Component
public class CedulaExtranjeriaParser extends BaseDocumentParser {

    @Override
    public boolean canParse(String rawContent) {
        if (rawContent == null || rawContent.length() < 50) {
            return false;
        }
        
        String upper = rawContent.toUpperCase();
        
        // Foreigner ID indicators
        return upper.contains("EXTRANJERIA") || upper.contains("EXTRANJERÍA") ||
               upper.contains("CE ") || upper.contains("FOREIGNER") ||
               (upper.contains("VISA") && !upper.contains("LICENCIA"));
    }

    @Override
    public ColombianDocumentResponse parse(String rawContent) {
        log.info("Parsing Foreigner ID. Length: {}", rawContent.length());
        
        try {
            Map<String, Object> additionalData = new HashMap<>();
            
            // Foreigner-specific information
            ColombianDocumentResponse.ForeignerInfo foreignerInfo = ColombianDocumentResponse.ForeignerInfo.builder()
                .countryOfOrigin(extractCountry(rawContent))
                .visaType(extractVisaType(rawContent))
                .build();
            
            return ColombianDocumentResponse.builder()
                .documentType(DocumentType.CEDULA_EXTRANJERIA)
                .documentTypeDescription(DocumentType.CEDULA_EXTRANJERIA.getDescription())
                .documentNumber(extractDocumentNumber(rawContent))
                .foreignerInfo(foreignerInfo)
                .additionalData(additionalData)
                .build();
                
        } catch (Exception e) {
            log.error(Constants.LOG_ERROR_PARSING_FOREIGNER_ID, e.getMessage());
            throw new BarcodeProcessingException(Constants.ERROR_PARSING_FOREIGNER_ID + e.getMessage(), e);
        }
    }

    @Override
    public DocumentType getDocumentType() {
        return DocumentType.CEDULA_EXTRANJERIA;
    }

    @Override
    public int getPriority() {
        return 70;
    }

    private String extractDocumentNumber(String rawContent) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\d{6,12}");
        java.util.regex.Matcher matcher = pattern.matcher(rawContent);
        
        if (matcher.find()) {
            return matcher.group().replaceFirst(Constants.REGEX_LEADING_ZEROS, Constants.EMPTY_STRING);
        }
        return null;
    }

    @SuppressWarnings("java:S1172") // Parameter kept for API consistency with other parsers
    private String extractCountry(String rawContent) {
        // Basic implementation - can be expanded with country list
        return null;
    }

    private String extractVisaType(String rawContent) {
        String upper = rawContent.toUpperCase();
        if (upper.contains("TRABAJO")) return "Work";
        if (upper.contains("ESTUDIANTE")) return "Student";
        if (upper.contains("RESIDENTE")) return "Resident";
        if (upper.contains("TURISTA")) return "Tourist";
        return null;
    }
}
