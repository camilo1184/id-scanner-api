package com.api.idscanner.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/**
 * Respuesta con la información extraída de una cédula colombiana (PDF417).
 */
@Data
@Builder
public class ColombianIdResponse {
    
    private String documentNumber;          // Número de cédula
    private String firstName;               // Primer nombre
    private String secondName;              // Segundo nombre
    private String firstSurname;            // Primer apellido
    private String secondSurname;           // Segundo apellido
    private String fullName;                // Nombre completo
    private String gender;                  // Género (M/F)
    private String genderDescription;       // Descripción del género (Masculino/Femenino)
    private LocalDate birthDate;            // Fecha de nacimiento
    private String bloodType;               // Tipo de sangre (RH)
    private String documentType;            // Tipo de documento
    private LocalDate expeditionDate;       // Fecha de expedición
    private String expeditionPlace;         // Código lugar de expedición
    private String birthPlace;              // Código lugar de nacimiento
    
    /**
     * Información adicional extraída del código.
     */
    @Data
    @Builder
    public static class AdditionalInfo {
        private String nit;                 // NIT si existe
        private String fingerprint;         // Código de huella dactilar
        private String verificationCode;    // Código de verificación
    }
    
    private AdditionalInfo additionalInfo;
}
