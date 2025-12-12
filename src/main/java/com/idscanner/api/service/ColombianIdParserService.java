package com.idscanner.api.service;

import com.idscanner.api.exception.IdDocumentParseException;
import com.idscanner.api.model.BarcodeData;
import com.idscanner.api.model.ColombianIdDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Service for parsing Colombian Identity Documents from PDF417 barcodes.
 * Supports Cédula (CC), Cédula de Extranjería (CE), and Driver's License.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ColombianIdParserService {
    
    private final BarcodeReaderService barcodeReaderService;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    
    /**
     * Parse Colombian ID document from uploaded image.
     *
     * @param file Image file containing PDF417 barcode
     * @return Parsed document data
     * @throws IdDocumentParseException if parsing fails
     */
    public ColombianIdDocument parseIdDocument(MultipartFile file) {
        try {
            // First, read the barcode
            BarcodeData barcodeData = barcodeReaderService.readBarcode(file);
            
            // Verify it's a PDF417 barcode
            if (!"PDF_417".equals(barcodeData.getFormat())) {
                throw new IdDocumentParseException(
                    "Expected PDF417 barcode, but found: " + barcodeData.getFormat()
                );
            }
            
            // Parse the PDF417 data
            return parsePdf417Data(barcodeData.getText());
            
        } catch (IdDocumentParseException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error parsing ID document: {}", e.getMessage());
            throw new IdDocumentParseException("Failed to parse ID document", e);
        }
    }
    
    /**
     * Parse PDF417 barcode data into ColombianIdDocument.
     * 
     * Colombian ID barcodes typically contain data in a structured format with fields
     * separated by specific delimiters. The exact format may vary by document type.
     */
    private ColombianIdDocument parsePdf417Data(String data) {
        if (data == null || data.isEmpty()) {
            throw new IdDocumentParseException("Barcode data is empty");
        }
        
        log.info("Parsing PDF417 data: {}", data.substring(0, Math.min(100, data.length())));
        
        ColombianIdDocument.ColombianIdDocumentBuilder builder = ColombianIdDocument.builder();
        builder.rawData(data);
        
        // Parse based on Colombian ID format
        // The format typically uses specific field codes followed by data
        // This is a simplified parser that handles common formats
        
        String[] lines = data.split("\n");
        ColombianIdDocument.DocumentType documentType = null;
        
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            // Try to extract fields based on common patterns
            if (line.startsWith("DL") || line.contains("LICENCIA")) {
                documentType = ColombianIdDocument.DocumentType.DRIVERS_LICENSE;
            } else if (line.contains("CEDULA DE EXTRANJERIA") || line.contains("CE")) {
                documentType = ColombianIdDocument.DocumentType.CEDULA_EXTRANJERIA;
            } else if (line.contains("CEDULA") || line.contains("CC")) {
                documentType = ColombianIdDocument.DocumentType.CEDULA;
            }
            
            // Parse field codes (AAMVA standard-like format used in many countries)
            if (line.length() > 3 && line.charAt(2) == ' ') {
                String code = line.substring(0, 2);
                String value = line.substring(3).trim();
                
                parseField(code, value, builder);
            }
        }
        
        // If document type not determined, default to CEDULA
        if (documentType == null) {
            documentType = ColombianIdDocument.DocumentType.CEDULA;
        }
        builder.documentType(documentType);
        
        return builder.build();
    }
    
    /**
     * Parse individual field based on field code.
     */
    private void parseField(String code, String value, ColombianIdDocument.ColombianIdDocumentBuilder builder) {
        if (value.isEmpty()) return;
        
        switch (code.toUpperCase()) {
            case "DA": // Document number
            case "DN":
                builder.documentNumber(value);
                break;
                
            case "DC": // First name
            case "GN":
                builder.firstName(value);
                break;
                
            case "DE": // Last name
            case "SN":
                builder.lastName(value);
                break;
                
            case "DB": // Date of birth
            case "BB":
                builder.dateOfBirth(parseDate(value));
                break;
                
            case "BC": // Gender
            case "SX":
                builder.gender(value);
                break;
                
            case "BT": // Blood type
                builder.bloodType(value);
                break;
                
            case "BP": // Place of birth
                builder.placeOfBirth(value);
                break;
                
            case "DD": // Issue date
                builder.issueDate(parseDate(value));
                break;
                
            case "DG": // Expiration date
            case "EX":
                builder.expirationDate(parseDate(value));
                break;
                
            default:
                log.debug("Unknown field code: {} with value: {}", code, value);
        }
    }
    
    /**
     * Parse date string in various formats.
     */
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        
        try {
            // Remove any non-digit characters
            String cleanDate = dateStr.replaceAll("[^0-9]", "");
            
            if (cleanDate.length() == 8) {
                return LocalDate.parse(cleanDate, DATE_FORMATTER);
            }
        } catch (DateTimeParseException e) {
            log.warn("Failed to parse date: {}", dateStr);
        }
        
        return null;
    }
}
