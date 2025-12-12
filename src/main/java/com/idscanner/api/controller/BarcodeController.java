package com.idscanner.api.controller;

import com.idscanner.api.dto.BarcodeGenerateRequest;
import com.idscanner.api.dto.BarcodeResponse;
import com.idscanner.api.model.BarcodeData;
import com.idscanner.api.service.BarcodeGeneratorService;
import com.idscanner.api.service.BarcodeReaderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for general barcode operations.
 * Supports reading and generating various barcode formats (QR, EAN, Code128, etc.).
 */
@RestController
@RequestMapping("/barcode")
@RequiredArgsConstructor
@Slf4j
public class BarcodeController {
    
    private final BarcodeReaderService barcodeReaderService;
    private final BarcodeGeneratorService barcodeGeneratorService;
    
    /**
     * Read/decode a barcode from an uploaded image.
     *
     * @param file Image file containing barcode
     * @return Decoded barcode data
     */
    @PostMapping(value = "/read", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BarcodeResponse> readBarcode(@RequestParam("file") MultipartFile file) {
        log.info("Reading barcode from file: {}", file.getOriginalFilename());
        
        BarcodeData barcodeData = barcodeReaderService.readBarcode(file);
        
        BarcodeResponse response = BarcodeResponse.builder()
                .format(barcodeData.getFormat())
                .text(barcodeData.getText())
                .success(true)
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Generate a barcode image.
     *
     * @param request Barcode generation parameters
     * @return Base64 encoded barcode image
     */
    @PostMapping("/generate")
    public ResponseEntity<BarcodeResponse> generateBarcode(@RequestBody BarcodeGenerateRequest request) {
        log.info("Generating barcode with format: {}", request.getFormat());
        
        String imageBase64 = barcodeGeneratorService.generateBarcode(
                request.getContent(),
                request.getFormat(),
                request.getWidth(),
                request.getHeight()
        );
        
        BarcodeResponse response = BarcodeResponse.builder()
                .format(request.getFormat())
                .text(request.getContent())
                .imageBase64(imageBase64)
                .success(true)
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Barcode service is running");
    }
}
