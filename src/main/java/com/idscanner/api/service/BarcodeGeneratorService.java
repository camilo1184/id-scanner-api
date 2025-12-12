package com.idscanner.api.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.oned.EAN13Writer;
import com.google.zxing.oned.EAN8Writer;
import com.google.zxing.pdf417.PDF417Writer;
import com.idscanner.api.exception.BarcodeProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for generating barcodes in various formats.
 * Supports QR Code, PDF417, Code 128, EAN-13, EAN-8, and more.
 */
@Service
@Slf4j
public class BarcodeGeneratorService {
    
    private static final int DEFAULT_WIDTH = 300;
    private static final int DEFAULT_HEIGHT = 300;
    
    /**
     * Generate a barcode in the specified format.
     *
     * @param content Content to encode
     * @param format Barcode format (QR_CODE, CODE_128, EAN_13, etc.)
     * @param width Width in pixels
     * @param height Height in pixels
     * @return Base64 encoded PNG image
     * @throws BarcodeProcessingException if generation fails
     */
    public String generateBarcode(String content, String format, Integer width, Integer height) {
        if (content == null || content.isEmpty()) {
            throw new BarcodeProcessingException("Content cannot be empty");
        }
        
        int w = (width != null && width > 0) ? width : DEFAULT_WIDTH;
        int h = (height != null && height > 0) ? height : DEFAULT_HEIGHT;
        
        try {
            BarcodeFormat barcodeFormat = parseBarcodeFormat(format);
            BitMatrix bitMatrix = generateBitMatrix(content, barcodeFormat, w, h);
            BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);
            
            return encodeImageToBase64(image);
        } catch (WriterException e) {
            log.error("Error generating barcode: {}", e.getMessage());
            throw new BarcodeProcessingException("Failed to generate barcode: " + e.getMessage(), e);
        } catch (IOException e) {
            log.error("Error encoding image: {}", e.getMessage());
            throw new BarcodeProcessingException("Failed to encode image", e);
        }
    }
    
    /**
     * Parse barcode format from string.
     */
    private BarcodeFormat parseBarcodeFormat(String format) {
        if (format == null || format.isEmpty()) {
            return BarcodeFormat.QR_CODE; // Default to QR Code
        }
        
        try {
            return BarcodeFormat.valueOf(format.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Unknown barcode format: {}, defaulting to QR_CODE", format);
            return BarcodeFormat.QR_CODE;
        }
    }
    
    /**
     * Generate BitMatrix for the given content and format.
     */
    private BitMatrix generateBitMatrix(String content, BarcodeFormat format, int width, int height) 
            throws WriterException {
        
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
        hints.put(EncodeHintType.MARGIN, 1);
        
        switch (format) {
            case QR_CODE:
                QRCodeWriter qrWriter = new QRCodeWriter();
                return qrWriter.encode(content, format, width, height, hints);
                
            case CODE_128:
                Code128Writer code128Writer = new Code128Writer();
                return code128Writer.encode(content, format, width, height, hints);
                
            case EAN_13:
                EAN13Writer ean13Writer = new EAN13Writer();
                return ean13Writer.encode(content, format, width, height, hints);
                
            case EAN_8:
                EAN8Writer ean8Writer = new EAN8Writer();
                return ean8Writer.encode(content, format, width, height, hints);
                
            case PDF_417:
                PDF417Writer pdf417Writer = new PDF417Writer();
                return pdf417Writer.encode(content, format, width, height, hints);
                
            default:
                // Use QR Code as fallback
                QRCodeWriter defaultWriter = new QRCodeWriter();
                return defaultWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
        }
    }
    
    /**
     * Encode BufferedImage to Base64 string.
     */
    private String encodeImageToBase64(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        byte[] imageBytes = baos.toByteArray();
        return Base64.getEncoder().encodeToString(imageBytes);
    }
}
