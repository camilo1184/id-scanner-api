package com.api.idscanner.service;

import com.api.idscanner.constants.Constants;
import com.api.idscanner.dto.BarcodeGenerateRequest;
import com.api.idscanner.dto.BarcodeResponse;
import com.api.idscanner.dto.BarcodeType;
import com.api.idscanner.exception.BarcodeProcessingException;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Implementation of the barcode reading and generation service.
 */
@Slf4j
@Service
public class BarcodeServiceImpl implements BarcodeService {

    @Override
    public BarcodeResponse readBarcodeFromImage(MultipartFile file) {
        log.info("Reading barcode from file: {}", file.getOriginalFilename());
        
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image == null) {
                throw new BarcodeProcessingException(Constants.ERROR_COULD_NOT_READ_IMAGE);
            }
            return decodeBarcodeImage(image);
        } catch (IOException e) {
            log.error(Constants.LOG_ERROR_READING_IMAGE_FILE, e);
            throw new BarcodeProcessingException(Constants.ERROR_PROCESSING_IMAGE_FILE + e.getMessage());
        }
    }

    @Override
    public BarcodeResponse readBarcodeFromUrl(String imageUrl) {
        log.info("Reading barcode from URL: {}", imageUrl);
        
        try {
            URL url = new URL(imageUrl);
            BufferedImage image = ImageIO.read(url);
            if (image == null) {
                throw new BarcodeProcessingException(Constants.ERROR_COULD_NOT_READ_IMAGE_URL);
            }
            return decodeBarcodeImage(image);
        } catch (IOException e) {
            log.error(Constants.LOG_ERROR_READING_IMAGE_URL, e);
            throw new BarcodeProcessingException(Constants.ERROR_GETTING_IMAGE_URL + e.getMessage());
        }
    }

    @Override
    public BarcodeResponse readBarcodeFromBase64(String base64Image) {
        log.info("Reading barcode from Base64");
        
        try {
            // Remove data:image prefix if exists
            String cleanBase64 = base64Image;
            if (base64Image.contains(",")) {
                cleanBase64 = base64Image.split(",")[1];
            }
            
            byte[] imageBytes = Base64.getDecoder().decode(cleanBase64);
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
            
            if (image == null) {
                throw new BarcodeProcessingException(Constants.ERROR_COULD_NOT_DECODE_BASE64);
            }
            return decodeBarcodeImage(image);
        } catch (IllegalArgumentException e) {
            log.error(Constants.LOG_ERROR_DECODING_BASE64, e);
            throw new BarcodeProcessingException(Constants.ERROR_INVALID_BASE64 + e.getMessage());
        } catch (IOException e) {
            log.error(Constants.LOG_ERROR_PROCESSING_BASE64_IMAGE, e);
            throw new BarcodeProcessingException(Constants.ERROR_PROCESSING_BASE64 + e.getMessage());
        }
    }

    @Override
    public String generateBarcode(BarcodeGenerateRequest request) {
        log.info("Generating barcode type: {} with content: {}",
                request.getBarcodeType(), request.getContent());
        
        try {
            BarcodeFormat format = mapToZxingFormat(request.getBarcodeType());
            
            // Validate content according to barcode type
            validateBarcodeContent(request.getContent(), request.getBarcodeType());
            
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.MARGIN, request.getMargin());
            
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                request.getContent(),
                format,
                request.getWidth(),
                request.getHeight(),
                hints
            );
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
            
        } catch (WriterException e) {
            log.error(Constants.LOG_ERROR_GENERATING_BARCODE, e);
            throw new BarcodeProcessingException(Constants.ERROR_GENERATING_BARCODE + e.getMessage());
        } catch (IOException e) {
            log.error(Constants.LOG_ERROR_WRITING_BARCODE_IMAGE, e);
            throw new BarcodeProcessingException(Constants.ERROR_PROCESSING_IMAGE + e.getMessage());
        }
    }

    /**
     * Decodes an image containing a barcode.
     */
    private BarcodeResponse decodeBarcodeImage(BufferedImage image) {
        try {
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            
            // Configure hints to support multiple barcode formats
            Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            hints.put(DecodeHintType.POSSIBLE_FORMATS, EnumSet.of(
                BarcodeFormat.EAN_13,
                BarcodeFormat.EAN_8,
                BarcodeFormat.UPC_A,
                BarcodeFormat.UPC_E,
                BarcodeFormat.CODE_39,
                BarcodeFormat.CODE_93,
                BarcodeFormat.CODE_128,
                BarcodeFormat.CODABAR,
                BarcodeFormat.ITF,
                BarcodeFormat.RSS_14,
                BarcodeFormat.RSS_EXPANDED,
                BarcodeFormat.DATA_MATRIX,
                BarcodeFormat.AZTEC,
                BarcodeFormat.PDF_417,
                BarcodeFormat.MAXICODE
            ));
            
            Result result = new MultiFormatReader().decode(bitmap, hints);
            
            return buildResponse(result);
            
        } catch (NotFoundException e) {
            log.warn("No barcode found in image");
            throw new BarcodeProcessingException("No barcode found in image.");
        }
    }

    /**
     * Builds the response with the decoding result.
     */
    private BarcodeResponse buildResponse(Result result) {
        BarcodeResponse response = new BarcodeResponse();
        response.setRawContent(result.getText());
        response.setBarcodeType(mapFromZxingFormat(result.getBarcodeFormat()));
        response.setBarcodeFormat(result.getBarcodeFormat().toString());
        response.setTimestamp(LocalDateTime.now());
        
        // Parse content according to type
        response.setParsedContent(parseContent(result.getText(), response.getBarcodeType()));
        
        // Add metadata
        BarcodeResponse.BarcodeMetadata metadata = new BarcodeResponse.BarcodeMetadata();
        if (result.getNumBits() > 0) {
            metadata.setNumBits(result.getNumBits());
        }
        if (result.getResultPoints() != null && result.getResultPoints().length > 0) {
            Map<String, Object> points = new HashMap<>();
            for (int i = 0; i < result.getResultPoints().length; i++) {
                ResultPoint point = result.getResultPoints()[i];
                if (point != null) {
                    points.put("point" + i, Map.of("x", point.getX(), "y", point.getY()));
                }
            }
            metadata.setResultPoints(points);
        }
        response.setMetadata(metadata);
        
        log.info("Barcode decoded successfully. Type: {}, Content: {}",
                response.getBarcodeType(), response.getRawContent());
        
        return response;
    }

    /**
     * Parses barcode content according to its type.
     */
    private Map<String, Object> parseContent(String content, BarcodeType type) {
        Map<String, Object> parsed = new HashMap<>();
        parsed.put(Constants.FIELD_VALUE, content);
        
        switch (type) {
            case EAN_13 -> {
                parsed.put(Constants.FIELD_TYPE, "EAN-13 (European Article Number)");
                parsed.put(Constants.FIELD_COUNTRY, getEAN13Country(content));
                parsed.put(Constants.FIELD_MANUFACTURER, content.substring(3, 7));
                parsed.put(Constants.FIELD_PRODUCT, content.substring(7, 12));
                parsed.put(Constants.FIELD_CHECK_DIGIT, content.substring(12));
            }
            case EAN_8 -> {
                parsed.put(Constants.FIELD_TYPE, "EAN-8 (Short EAN)");
                parsed.put(Constants.FIELD_COUNTRY, getEAN8Country(content));
                parsed.put(Constants.FIELD_PRODUCT, content.substring(2, 7));
                parsed.put(Constants.FIELD_CHECK_DIGIT, content.substring(7));
            }
            case UPC_A -> {
                parsed.put(Constants.FIELD_TYPE, "UPC-A (Universal Product Code)");
                parsed.put(Constants.FIELD_NUMBER_SYSTEM, content.substring(0, 1));
                parsed.put(Constants.FIELD_MANUFACTURER, content.substring(1, 6));
                parsed.put(Constants.FIELD_PRODUCT, content.substring(6, 11));
                parsed.put(Constants.FIELD_CHECK_DIGIT, content.substring(11));
            }
            case UPC_E -> {
                parsed.put(Constants.FIELD_TYPE, "UPC-E (Compressed UPC)");
                parsed.put(Constants.FIELD_VALUE, content);
            }
            case CODE_128 -> {
                parsed.put(Constants.FIELD_TYPE, "Code 128 (High-density barcode)");
                parsed.put(Constants.FIELD_ALPHANUMERIC, true);
            }
            case CODE_39 -> {
                parsed.put(Constants.FIELD_TYPE, "Code 39 (Alpha39)");
                parsed.put(Constants.FIELD_ALPHANUMERIC, true);
            }
            case CODE_93 -> {
                parsed.put(Constants.FIELD_TYPE, "Code 93");
                parsed.put(Constants.FIELD_ALPHANUMERIC, true);
            }
            case ITF -> {
                parsed.put(Constants.FIELD_TYPE, "ITF (Interleaved 2 of 5)");
                parsed.put(Constants.FIELD_NUMERIC_ONLY, true);
            }
            case CODABAR -> {
                parsed.put(Constants.FIELD_TYPE, "Codabar");
                parsed.put(Constants.FIELD_USAGE, "Libraries, blood banks, air parcel services");
            }
            case PDF_417 -> {
                parsed.put(Constants.FIELD_TYPE, "PDF417 (2D barcode)");
                parsed.put(Constants.FIELD_IS_2D, true);
            }
            case DATA_MATRIX -> {
                parsed.put(Constants.FIELD_TYPE, "Data Matrix (2D barcode)");
                parsed.put(Constants.FIELD_IS_2D, true);
            }
            case AZTEC -> {
                parsed.put(Constants.FIELD_TYPE, "Aztec Code (2D barcode)");
                parsed.put(Constants.FIELD_IS_2D, true);
            }
            default -> parsed.put(Constants.FIELD_TYPE, "Unknown barcode type");
        }
        
        return parsed;
    }

    /**
     * Gets the country of origin for EAN-13 codes.
     */
    private String getEAN13Country(String ean) {
        String prefix = ean.substring(0, 3);
        int prefixNum = Integer.parseInt(prefix);
        
        // Use switch expression for better performance and readability
        return switch (prefixNum) {
            case 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19,
                 30, 31, 32, 33, 34, 35, 36, 37, 38, 39 -> Constants.COUNTRY_USA_CANADA;
            case 20, 21, 22, 23, 24, 25, 26, 27, 28, 29 -> "In-store";
            case 40, 41, 42, 43, 44 -> "Germany";
            case 45, 46, 47, 48, 49 -> "Japan";
            case 50 -> "UK";
            case 54 -> "Belgium & Luxembourg";
            case 57 -> "Denmark";
            case 64 -> "Finland";
            case 70 -> "Norway";
            case 73 -> "Sweden";
            case 76 -> "Switzerland";
            case 84 -> "Spain";
            case 87 -> "Netherlands";
            case 90, 91 -> "Austria";
            case 93 -> "Australia";
            case 750 -> "Mexico";
            case 789, 790 -> "Brazil";
            default -> {
                if (prefixNum >= 800 && prefixNum <= 839) yield "Italy";
                yield "Unknown";
            }
        };
    }

    /**
     * Gets the country of origin for EAN-8 codes.
     */
    private String getEAN8Country(String ean) {
        String prefix = ean.substring(0, 2);
        int prefixNum = Integer.parseInt(prefix);
        
        if (prefixNum >= 0 && prefixNum <= 13) return Constants.COUNTRY_USA_CANADA;
        if (prefixNum >= 20 && prefixNum <= 29) return "In-store";
        if (prefixNum >= 30 && prefixNum <= 37) return "France";
        if (prefixNum >= 40 && prefixNum <= 44) return "Germany";
        if (prefixNum >= 45 && prefixNum <= 49) return "Japan";
        if (prefixNum == 50) return "UK";
        
        return "Unknown";
    }

    /**
     * Maps internal barcode type to ZXing format.
     */
    private BarcodeFormat mapToZxingFormat(BarcodeType type) {
        return switch (type) {
            case EAN_13 -> BarcodeFormat.EAN_13;
            case EAN_8 -> BarcodeFormat.EAN_8;
            case UPC_A -> BarcodeFormat.UPC_A;
            case UPC_E -> BarcodeFormat.UPC_E;
            case CODE_39 -> BarcodeFormat.CODE_39;
            case CODE_93 -> BarcodeFormat.CODE_93;
            case CODE_128 -> BarcodeFormat.CODE_128;
            case CODABAR -> BarcodeFormat.CODABAR;
            case ITF -> BarcodeFormat.ITF;
            case RSS_14 -> BarcodeFormat.RSS_14;
            case RSS_EXPANDED -> BarcodeFormat.RSS_EXPANDED;
            case DATA_MATRIX -> BarcodeFormat.DATA_MATRIX;
            case AZTEC -> BarcodeFormat.AZTEC;
            case PDF_417 -> BarcodeFormat.PDF_417;
            case MAXICODE -> BarcodeFormat.MAXICODE;
            default -> BarcodeFormat.CODE_128;
        };
    }

    /**
     * Maps ZXing format to internal barcode type.
     */
    private BarcodeType mapFromZxingFormat(BarcodeFormat format) {
        return switch (format) {
            case EAN_13 -> BarcodeType.EAN_13;
            case EAN_8 -> BarcodeType.EAN_8;
            case UPC_A -> BarcodeType.UPC_A;
            case UPC_E -> BarcodeType.UPC_E;
            case CODE_39 -> BarcodeType.CODE_39;
            case CODE_93 -> BarcodeType.CODE_93;
            case CODE_128 -> BarcodeType.CODE_128;
            case CODABAR -> BarcodeType.CODABAR;
            case ITF -> BarcodeType.ITF;
            case RSS_14 -> BarcodeType.RSS_14;
            case RSS_EXPANDED -> BarcodeType.RSS_EXPANDED;
            case DATA_MATRIX -> BarcodeType.DATA_MATRIX;
            case AZTEC -> BarcodeType.AZTEC;
            case PDF_417 -> BarcodeType.PDF_417;
            case MAXICODE -> BarcodeType.MAXICODE;
            default -> BarcodeType.UNKNOWN;
        };
    }

    /**
     * Validates content according to barcode type.
     */
    private void validateBarcodeContent(String content, BarcodeType type) {
        switch (type) {
            case EAN_13 -> {
                if (!content.matches("^\\d{13}$")) {
                    throw new BarcodeProcessingException("EAN-13 must contain exactly 13 numeric digits");
                }
            }
            case EAN_8 -> {
                if (!content.matches("^\\d{8}$")) {
                    throw new BarcodeProcessingException("EAN-8 must contain exactly 8 numeric digits");
                }
            }
            case UPC_A -> {
                if (!content.matches("^\\d{12}$")) {
                    throw new BarcodeProcessingException("UPC-A must contain exactly 12 numeric digits");
                }
            }
            case UPC_E -> {
                if (!content.matches("^\\d{8}$")) {
                    throw new BarcodeProcessingException("UPC-E must contain exactly 8 numeric digits");
                }
            }
            case ITF -> {
                if (!content.matches("^\\d+$") || content.length() % 2 != 0) {
                    throw new BarcodeProcessingException("ITF must contain an even number of numeric digits");
                }
            }
            case CODE_39 -> {
                if (!content.matches("^[A-Z0-9\\-. $/+%*]+$")) {
                    throw new BarcodeProcessingException("Code 39 only allows uppercase alphanumeric characters and special symbols (-.$/+%*)");
                }
            }
            default -> {
                // CODE_128 and others allow almost any content
            }
        }
    }
}
