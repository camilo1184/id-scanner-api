package com.api.idscanner.service;

import com.api.idscanner.dto.BarcodeResponse;
import com.api.idscanner.dto.BarcodeType;
import com.api.idscanner.dto.ColombianIdResponse;
import com.api.idscanner.exception.BarcodeProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Implementación del servicio para extraer información de cédulas colombianas.
 * 
 * Estructura del PDF417 de la cédula colombiana (nueva estructura):
 * El contenido tiene el siguiente formato basado en análisis de datos reales:
 * 
 * Ejemplo: 020316104302A         021074178292      157821120003146830MUÑOZ                  LOVERA                 CAMILO                 ERNESTO                0M19810317015001O+ 2
 * 
 * - Posición 0-6: Fecha de expedición (DDMMYY)
 * - Posición 6-10: Código lugar de expedición
 * - Posición 10-48: Datos complementarios/NIT
 * - Posición 48-58: Número de cédula (10 dígitos)
 * - Posición 58-81: Primer apellido (23 caracteres con espacios)
 * - Posición 81-104: Segundo apellido (23 caracteres con espacios)
 * - Posición 104-127: Primer nombre (23 caracteres con espacios)
 * - Posición 127-150: Segundo nombre (23 caracteres con espacios)
 * - Posición 150-151: Código adicional (0)
 * - Posición 151-152: Género (M/F)
 * - Posición 152-160: Fecha de nacimiento (YYYYMMDD)
 * - Posición 160-166: Código lugar nacimiento
 * - Posición 166-169: Tipo de sangre (RH)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ColombianIdServiceImpl implements ColombianIdService {

    private final BarcodeService barcodeService;
    
    private static final DateTimeFormatter DATE_FORMAT_YYYYMMDD = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter DATE_FORMAT_DDMMYY = DateTimeFormatter.ofPattern("ddMMyy");

    @Override
    public ColombianIdResponse extractFromImage(MultipartFile file) {
        log.info("Extrayendo información de cédula desde imagen: {}", file.getOriginalFilename());
        
        BarcodeResponse barcodeResponse = barcodeService.readBarcodeFromImage(file);
        validatePdf417(barcodeResponse);
        
        return parseRawContent(barcodeResponse.getRawContent());
    }

    @Override
    public ColombianIdResponse extractFromUrl(String imageUrl) {
        log.info("Extrayendo información de cédula desde URL: {}", imageUrl);
        
        BarcodeResponse barcodeResponse = barcodeService.readBarcodeFromUrl(imageUrl);
        validatePdf417(barcodeResponse);
        
        return parseRawContent(barcodeResponse.getRawContent());
    }

    @Override
    public ColombianIdResponse extractFromBase64(String base64Image) {
        log.info("Extrayendo información de cédula desde Base64");
        
        BarcodeResponse barcodeResponse = barcodeService.readBarcodeFromBase64(base64Image);
        validatePdf417(barcodeResponse);
        
        return parseRawContent(barcodeResponse.getRawContent());
    }

    @Override
    public ColombianIdResponse parseRawContent(String rawContent) {
        log.info("Parseando contenido de cédula colombiana. Longitud: {}", 
                rawContent != null ? rawContent.length() : 0);
        
        if (rawContent == null || rawContent.length() < 160) {
            throw new BarcodeProcessingException(
                "El contenido del código no corresponde a una cédula colombiana válida. " +
                "Longitud mínima requerida: 160 caracteres, recibida: " + 
                (rawContent == null ? 0 : rawContent.length())
            );
        }
        
        try {
            log.debug("Raw content: {}", rawContent);
            
            // Fecha de expedición (DDMMYY) - posición 0-6
            String expeditionDateStr = extractAndTrim(rawContent, 0, 6);
            LocalDate expeditionDate = parseExpeditionDate(expeditionDateStr);
            
            // Código lugar de expedición - posición 6-10
            String expeditionPlaceCode = extractAndTrim(rawContent, 6, 10);
            
            // Número de cédula - posición 48-58 (10 dígitos)
            String documentNumber = extractAndTrim(rawContent, 48, 58);
            // Remover ceros a la izquierda para mostrar el número real
            documentNumber = documentNumber.replaceFirst("^0+(?!$)", "");
            
            // Primer apellido - posición 58-81 (23 caracteres)
            String firstSurname = extractAndTrim(rawContent, 58, 81);
            
            // Segundo apellido - posición 81-104 (23 caracteres)
            String secondSurname = extractAndTrim(rawContent, 81, 104);
            
            // Primer nombre - posición 104-127 (23 caracteres)
            String firstName = extractAndTrim(rawContent, 104, 127);
            
            // Segundo nombre - posición 127-150 (23 caracteres)
            String secondName = extractAndTrim(rawContent, 127, 150);
            
            // Género - posición 151 (después del '0')
            String genderCode = extractAndTrim(rawContent, 151, 152);
            String gender = genderCode;
            String genderDescription = parseGender(genderCode);
            
            // Fecha de nacimiento (YYYYMMDD) - posición 152-160
            String birthDateStr = extractAndTrim(rawContent, 152, 160);
            LocalDate birthDate = parseBirthDate(birthDateStr);
            
            // Código lugar de nacimiento - posición 160-166
            String birthPlaceCode = extractAndTrim(rawContent, 160, 166);
            
            // Tipo de sangre (RH) - posición 166 en adelante
            String bloodType = extractBloodType(rawContent, 166);
            
            // Construir nombre completo
            String fullName = buildFullName(firstName, secondName, firstSurname, secondSurname);
            
            // NIT y datos complementarios
            String complementaryData = extractAndTrim(rawContent, 10, 48);
            
            // Información adicional
            ColombianIdResponse.AdditionalInfo additionalInfo = ColombianIdResponse.AdditionalInfo.builder()
                .nit(complementaryData.isEmpty() ? null : complementaryData)
                .fingerprint(rawContent.length() > 170 ? "Datos biométricos presentes" : null)
                .verificationCode(expeditionDateStr + expeditionPlaceCode)
                .build();
            
            ColombianIdResponse response = ColombianIdResponse.builder()
                .documentNumber(documentNumber)
                .firstName(firstName)
                .secondName(secondName.isEmpty() ? null : secondName)
                .firstSurname(firstSurname)
                .secondSurname(secondSurname.isEmpty() ? null : secondSurname)
                .fullName(fullName)
                .gender(gender)
                .genderDescription(genderDescription)
                .birthDate(birthDate)
                .bloodType(bloodType)
                .documentType("Cédula de Ciudadanía")
                .expeditionDate(expeditionDate)
                .expeditionPlace(expeditionPlaceCode)
                .birthPlace(birthPlaceCode)
                .additionalInfo(additionalInfo)
                .build();
            
            log.info("Cédula parseada exitosamente. Número: {}, Nombre: {}", 
                    documentNumber, fullName);
            
            return response;
            
        } catch (Exception e) {
            log.error("Error parseando cédula colombiana: {}", e.getMessage(), e);
            throw new BarcodeProcessingException(
                "Error al procesar la información de la cédula: " + e.getMessage()
            );
        }
    }

    /**
     * Valida que el código leído sea un PDF417.
     */
    private void validatePdf417(BarcodeResponse response) {
        if (response.getBarcodeType() != BarcodeType.PDF_417) {
            throw new BarcodeProcessingException(
                "El código de barras no es PDF417. Tipo detectado: " + response.getBarcodeType() +
                ". Las cédulas colombianas usan códigos PDF417."
            );
        }
    }

    /**
     * Extrae un substring y elimina espacios en blanco.
     */
    private String extractAndTrim(String content, int start, int end) {
        if (content.length() < end) {
            end = content.length();
        }
        if (start >= content.length()) {
            return "";
        }
        return content.substring(start, end).trim();
    }

    /**
     * Parsea el código de género.
     */
    private String parseGender(String code) {
        return switch (code.toUpperCase()) {
            case "M" -> "Masculino";
            case "F" -> "Femenino";
            default -> code;
        };
    }

    /**
     * Parsea la fecha de expedición (formato DDMMYY).
     */
    private LocalDate parseExpeditionDate(String dateStr) {
        try {
            if (dateStr == null || dateStr.length() != 6) {
                return null;
            }
            return LocalDate.parse(dateStr, DATE_FORMAT_DDMMYY);
        } catch (DateTimeParseException e) {
            log.warn("No se pudo parsear la fecha de expedición: {}", dateStr);
            return null;
        }
    }

    /**
     * Parsea la fecha de nacimiento (formato YYYYMMDD).
     */
    private LocalDate parseBirthDate(String dateStr) {
        try {
            if (dateStr == null || dateStr.length() != 8) {
                return null;
            }
            return LocalDate.parse(dateStr, DATE_FORMAT_YYYYMMDD);
        } catch (DateTimeParseException e) {
            log.warn("No se pudo parsear la fecha de nacimiento: {}", dateStr);
            return null;
        }
    }

    /**
     * Extrae el tipo de sangre del contenido.
     */
    private String extractBloodType(String content, int startPos) {
        if (content.length() <= startPos + 3) {
            return null;
        }
        
        String bloodSection = content.substring(startPos, Math.min(startPos + 10, content.length()));
        
        // Try to find blood type using pattern matching
        String bloodType = findBloodTypeInSection(bloodSection);
        if (bloodType != null) {
            return bloodType;
        }
        
        // Intentar extraer directamente
        String extracted = extractAndTrim(content, startPos, startPos + 3);
        if (extracted.matches("[ABO]{1,2}[+-]?")) {
            return extracted;
        }
        
        return bloodSection.trim();
    }
    
    /**
     * Finds blood type pattern in a section of text.
     */
    private String findBloodTypeInSection(String bloodSection) {
        // Blood type patterns ordered by specificity - AB before A/B
        String[][] patterns = {
            {"AB+", "AB+"}, {"AB-", "AB-"},
            {"O+", "O+"}, {"O +", "O+"}, {"O-", "O-"}, {"O -", "O-"},
            {"A+", "A+"}, {"A +", "A+"}, {"A-", "A-"}, {"A -", "A-"},
            {"B+", "B+"}, {"B +", "B+"}, {"B-", "B-"}, {"B -", "B-"}
        };
        
        for (String[] pattern : patterns) {
            if (bloodSection.contains(pattern[0])) {
                return pattern[1];
            }
        }
        return null;
    }

    /**
     * Construye el nombre completo.
     */
    private String buildFullName(String firstName, String secondName, 
                                  String firstSurname, String secondSurname) {
        StringBuilder fullName = new StringBuilder();
        
        if (!firstName.isEmpty()) {
            fullName.append(firstName);
        }
        if (!secondName.isEmpty()) {
            fullName.append(" ").append(secondName);
        }
        if (!firstSurname.isEmpty()) {
            fullName.append(" ").append(firstSurname);
        }
        if (!secondSurname.isEmpty()) {
            fullName.append(" ").append(secondSurname);
        }
        
        return fullName.toString().trim();
    }
}
