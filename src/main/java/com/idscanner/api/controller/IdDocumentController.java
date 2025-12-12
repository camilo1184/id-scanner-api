package com.idscanner.api.controller;

import com.idscanner.api.dto.IdDocumentResponse;
import com.idscanner.api.model.ColombianIdDocument;
import com.idscanner.api.service.ColombianIdParserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for Colombian ID document operations.
 * Handles parsing of Cédula, Cédula de Extranjería, and Driver's License.
 */
@RestController
@RequestMapping("/id-document")
@RequiredArgsConstructor
@Slf4j
public class IdDocumentController {
    
    private final ColombianIdParserService colombianIdParserService;
    
    /**
     * Scan and parse a Colombian ID document from an uploaded image.
     * The image should contain a PDF417 barcode.
     *
     * @param file Image file containing PDF417 barcode
     * @return Parsed document data
     */
    @PostMapping(value = "/scan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<IdDocumentResponse> scanIdDocument(@RequestParam("file") MultipartFile file) {
        log.info("Scanning ID document from file: {}", file.getOriginalFilename());
        
        ColombianIdDocument document = colombianIdParserService.parseIdDocument(file);
        
        IdDocumentResponse response = IdDocumentResponse.builder()
                .document(document)
                .success(true)
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("ID document service is running");
    }
}
