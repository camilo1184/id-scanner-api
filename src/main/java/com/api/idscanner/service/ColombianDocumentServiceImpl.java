package com.api.idscanner.service;

import com.api.idscanner.constants.Constants;
import com.api.idscanner.dto.BarcodeResponse;
import com.api.idscanner.dto.BarcodeType;
import com.api.idscanner.dto.ColombianDocumentResponse;
import com.api.idscanner.exception.BarcodeProcessingException;
import com.api.idscanner.service.parser.DocumentParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.List;

/**
 * Implementation of the service for extracting information from Colombian documents.
 * Uses a parser system to support multiple document types.
 */
@Slf4j
@Service
public class ColombianDocumentServiceImpl implements ColombianDocumentService {

    private final BarcodeService barcodeService;
    private final List<DocumentParser> parsers;

    public ColombianDocumentServiceImpl(BarcodeService barcodeService, List<DocumentParser> parsers) {
        this.barcodeService = barcodeService;
        // Ordenar parsers por prioridad (mayor prioridad primero)
        this.parsers = parsers.stream()
            .sorted(Comparator.comparingInt(DocumentParser::getPriority).reversed())
            .toList();
        
        log.info("Initialized ColombianDocumentService with {} parsers", this.parsers.size());
        parsers.forEach(p -> log.debug("Parser registered: {} (priority: {})", 
            p.getDocumentType(), p.getPriority()));
    }

    @Override
    public ColombianDocumentResponse extractFromImage(MultipartFile file) {
        log.info("Extracting document information from image: {}", file.getOriginalFilename());
        
        BarcodeResponse barcodeResponse = barcodeService.readBarcodeFromImage(file);
        validateBarcode(barcodeResponse);
        
        return parseRawContent(barcodeResponse.getRawContent());
    }

    @Override
    public ColombianDocumentResponse extractFromUrl(String imageUrl) {
        log.info("Extracting document information from URL: {}", imageUrl);
        
        BarcodeResponse barcodeResponse = barcodeService.readBarcodeFromUrl(imageUrl);
        validateBarcode(barcodeResponse);
        
        return parseRawContent(barcodeResponse.getRawContent());
    }

    @Override
    public ColombianDocumentResponse extractFromBase64(String base64Image) {
        log.info("Extracting document information from Base64");
        
        BarcodeResponse barcodeResponse = barcodeService.readBarcodeFromBase64(base64Image);
        validateBarcode(barcodeResponse);
        
        return parseRawContent(barcodeResponse.getRawContent());
    }

    @Override
    public ColombianDocumentResponse parseRawContent(String rawContent) {
        log.info("Parsing document content. Length: {}", 
                rawContent != null ? rawContent.length() : 0);
        log.info("Contenido raw (primeros 50 chars): '{}'", 
                rawContent != null && rawContent.length() > 50 ? rawContent.substring(0, 50) : rawContent);
        
        if (rawContent == null || rawContent.isEmpty()) {
            throw new BarcodeProcessingException("Barcode content is empty");
        }
        
        // Buscar el parser adecuado - evaluando en orden de prioridad
        for (DocumentParser parser : parsers) {
            log.info("Evaluating parser: {} (priority: {})", parser.getDocumentType(), parser.getPriority());
            boolean canParse = parser.canParse(rawContent);
            log.info("Parser {} canParse = {}", parser.getDocumentType(), canParse);
            
            if (canParse) {
                log.info("Using parser: {} to process the document", parser.getDocumentType());
                try {
                    ColombianDocumentResponse response = parser.parse(rawContent);
                    log.info("Document parsed successfully. Type: {}, Number: {}", 
                            response.getDocumentType(), response.getDocumentNumber());
                    return response;
                } catch (Exception e) {
                    log.warn("Parser {} failed: {}. Trying next parser...", 
                            parser.getDocumentType(), e.getMessage());
                    // Continuar con el siguiente parser
                }
            }
        }
        
        throw new BarcodeProcessingException(
            Constants.ERROR_COULD_NOT_IDENTIFY_DOCUMENT +
            "Content does not match any known format."
        );
    }

    /**
     * Validates that the barcode is valid for documents.
     * Accepts PDF417 (the most common) but also other 2D formats.
     */
    private void validateBarcode(BarcodeResponse response) {
        BarcodeType type = response.getBarcodeType();
        
        // PDF417 is the standard for Colombian documents
        if (type == BarcodeType.PDF_417) {
            return;
        }
        
        // Also accept other 2D codes that could be used
        if (type == BarcodeType.DATA_MATRIX || type == BarcodeType.AZTEC) {
            log.warn("Barcode is not PDF417 (it is {}). " +
                    "Colombian documents normally use PDF417.", type);
            return;
        }
        
        throw new BarcodeProcessingException(
            "Barcode is not compatible with Colombian documents. " +
            "Detected type: " + type + ". Expected PDF417."
        );
    }
}
