package com.idscanner.api.service;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.idscanner.api.exception.BarcodeProcessingException;
import com.idscanner.api.model.BarcodeData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for reading barcodes from images.
 * Supports PDF417, QR Code, EAN, Code 128, and other formats.
 */
@Service
@Slf4j
public class BarcodeReaderService {
    
    private final MultiFormatReader reader;
    
    public BarcodeReaderService() {
        this.reader = new MultiFormatReader();
        
        // Configure hints for better detection
        Map<DecodeHintType, Object> hints = new HashMap<>();
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        hints.put(DecodeHintType.POSSIBLE_FORMATS, java.util.Arrays.asList(BarcodeFormat.values()));
        reader.setHints(hints);
    }
    
    /**
     * Read barcode from uploaded image file.
     *
     * @param file Image file containing barcode
     * @return Decoded barcode data
     * @throws BarcodeProcessingException if barcode cannot be read
     */
    public BarcodeData readBarcode(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BarcodeProcessingException("File is empty");
        }
        
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image == null) {
                throw new BarcodeProcessingException("Invalid image format");
            }
            
            return readBarcodeFromImage(image);
        } catch (IOException e) {
            log.error("Error reading file: {}", e.getMessage());
            throw new BarcodeProcessingException("Failed to read image file", e);
        }
    }
    
    /**
     * Read barcode from BufferedImage.
     *
     * @param image BufferedImage containing barcode
     * @return Decoded barcode data
     * @throws BarcodeProcessingException if barcode cannot be read
     */
    public BarcodeData readBarcodeFromImage(BufferedImage image) {
        try {
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            
            Result result = reader.decode(bitmap);
            
            return BarcodeData.builder()
                    .format(result.getBarcodeFormat().toString())
                    .text(result.getText())
                    .rawBytes(result.getRawBytes())
                    .build();
                    
        } catch (NotFoundException e) {
            log.warn("No barcode found in image");
            throw new BarcodeProcessingException("No barcode found in the image");
        } catch (Exception e) {
            log.error("Error decoding barcode: {}", e.getMessage());
            throw new BarcodeProcessingException("Failed to decode barcode", e);
        }
    }
}
