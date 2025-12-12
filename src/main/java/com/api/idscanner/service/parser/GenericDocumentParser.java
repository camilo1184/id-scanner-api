package com.api.idscanner.service.parser;

import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.dto.DocumentType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Generic parser for unidentified documents.
 * This parser acts as fallback when no other parser can process the content.
 */
@Slf4j
@Component
public class GenericDocumentParser implements DocumentParser {

    @Override
    public boolean canParse(String rawContent) {
        // Can always parse (it's the fallback)
        return rawContent != null && !rawContent.isEmpty();
    }

    @Override
    public ColombianDocumentResponse parse(String rawContent) {
        log.info("Parsing generic document. Length: {}", rawContent.length());
        
        Map<String, Object> additionalData = new HashMap<>();
        additionalData.put("rawContent", rawContent);
        
        // Try to extract basic information
        String possibleDocNumber = extractPossibleDocumentNumber(rawContent);
        String possibleName = extractPossibleName(rawContent);
        
        return ColombianDocumentResponse.builder()
            .documentType(DocumentType.UNKNOWN)
            .documentTypeDescription("Unidentified document - Requires manual analysis")
            .documentNumber(possibleDocNumber)
            .fullName(possibleName)
            .additionalData(additionalData)
            .build();
    }

    @Override
    public DocumentType getDocumentType() {
        return DocumentType.UNKNOWN;
    }

    @Override
    public int getPriority() {
        return -100; // Lowest priority - only used as fallback
    }

    private String extractPossibleDocumentNumber(String rawContent) {
        // Look for numeric sequences that could be document numbers
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\d{6,12}");
        java.util.regex.Matcher matcher = pattern.matcher(rawContent);
        
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }

    private String extractPossibleName(String rawContent) {
        // Look for uppercase letter sequences that could be names
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("[A-ZÁÉÍÓÚÑ]{3,}(?:\\s+[A-ZÁÉÍÓÚÑ]{3,}){0,10}");
        java.util.regex.Matcher matcher = pattern.matcher(rawContent);
        
        if (matcher.find()) {
            return matcher.group().trim();
        }
        return null;
    }
}
