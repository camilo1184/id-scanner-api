package com.api.idscanner.service;

import com.api.idscanner.dto.ColombianDocumentResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service for extracting Colombian document information.
 * Supports multiple types: Citizenship ID, Foreigner ID,
 * Driver's License, etc.
 */
public interface ColombianDocumentService {
    
    /**
     * Extracts document information from an image.
     *
     * @param file Image file with barcode
     * @return Extracted document information
     */
    ColombianDocumentResponse extractFromImage(MultipartFile file);
    
    /**
     * Extracts document information from a URL.
     *
     * @param imageUrl URL of image with barcode
     * @return Extracted document information
     */
    ColombianDocumentResponse extractFromUrl(String imageUrl);
    
    /**
     * Extracts document information from Base64.
     *
     * @param base64Image Image in Base64 format
     * @return Extracted document information
     */
    ColombianDocumentResponse extractFromBase64(String base64Image);
    
    /**
     * Parses raw barcode content.
     *
     * @param rawContent Raw barcode content
     * @return Extracted document information
     */
    ColombianDocumentResponse parseRawContent(String rawContent);
}
