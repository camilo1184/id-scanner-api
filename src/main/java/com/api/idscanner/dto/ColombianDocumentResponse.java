package com.api.idscanner.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

/**
 * Respuesta unificada con la información extraída de cualquier documento colombiano (PDF417).
 * Soporta: Cédula de Ciudadanía, Cédula de Extranjería, Tarjeta de Identidad, 
 * Licencia de Conducción, Pasaporte, etc.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ColombianDocumentResponse {
    
    // === Información del documento ===
    private DocumentType documentType;          // Tipo de documento detectado
    private String documentTypeDescription;     // Descripción del tipo de documento
    private String documentNumber;              // Número del documento
    
    // === Información personal ===
    private String firstName;                   // Primer nombre
    private String secondName;                  // Segundo nombre
    private String firstSurname;                // Primer apellido
    private String secondSurname;               // Segundo apellido
    private String fullName;                    // Nombre completo
    private String gender;                      // Género (M/F)
    private String genderDescription;           // Descripción del género
    private LocalDate birthDate;                // Fecha de nacimiento
    private String birthPlace;                  // Lugar de nacimiento
    private String nationality;                 // Nacionalidad
    
    // === Información biométrica ===
    private String bloodType;                   // Tipo de sangre (RH)
    private String fingerprint;                 // Información de huella
    
    // === Información de expedición ===
    private LocalDate expeditionDate;           // Fecha de expedición
    private String expeditionPlace;             // Lugar de expedición
    private LocalDate expirationDate;           // Fecha de vencimiento
    
    // === Información específica de licencia de conducción ===
    private LicenseInfo licenseInfo;
    
    // === Información específica de cédula de extranjería ===
    private ForeignerInfo foreignerInfo;
    
    // === Datos adicionales ===
    private Map<String, Object> additionalData; // Datos adicionales dinámicos
    
    /**
     * Información específica para Licencia de Conducción.
     */
    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class LicenseInfo {
        private String category;                // Categoría (A1, A2, B1, B2, B3, C1, C2, C3)
        private LocalDate categoryExpiration;   // Fecha vencimiento de categoría
        private String restrictions;            // Restricciones
        private String serviceType;             // Tipo de servicio (Particular/Público)
        private String transitAuthority;        // Organismo de tránsito
    }
    
    /**
     * Información específica para Cédula de Extranjería.
     */
    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ForeignerInfo {
        private String countryOfOrigin;         // País de origen
        private String visaType;                // Tipo de visa
        private LocalDate entryDate;            // Fecha de entrada al país
        private String migrationType;           // Tipo de migración
    }
    
}
