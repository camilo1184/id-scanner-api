package com.api.idscanner.service;

import com.api.idscanner.dto.ColombianIdResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service for extracting Colombian ID card information from PDF417.
 */
public interface ColombianIdService {
    
    /**
     * Extracts Colombian ID card information from an image with PDF417 code.
     *
     * @param file Image file with PDF417 code
     * @return Structured ID card information
     */
    ColombianIdResponse extractFromImage(MultipartFile file);
    
    /**
     * Extracts Colombian ID card information from an image URL.
     *
     * @param imageUrl URL of image with PDF417 code
     * @return Structured ID card information
     */
    ColombianIdResponse extractFromUrl(String imageUrl);
    
    /**
     * Extracts Colombian ID card information from Base64 image.
     *
     * @param base64Image Image in Base64 format
     * @return Structured ID card information
     */
    ColombianIdResponse extractFromBase64(String base64Image);
    
    /**
     * Parses the raw PDF417 content of a Colombian ID card.
     *
     * @param rawContent Raw PDF417 code content
     * @return Structured ID card information
     */
    ColombianIdResponse parseRawContent(String rawContent);
}
