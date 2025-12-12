package com.idscanner.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Represents data extracted from a Colombian Identity Document.
 * Supports Cédula (Citizenship Card), Cédula de Extranjería (Alien ID), 
 * and Driver's License.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColombianIdDocument {
    
    /**
     * Type of document (CC, CE, LICENSE)
     */
    private DocumentType documentType;
    
    /**
     * Document number
     */
    private String documentNumber;
    
    /**
     * First name(s)
     */
    private String firstName;
    
    /**
     * Last name(s)
     */
    private String lastName;
    
    /**
     * Date of birth
     */
    private LocalDate dateOfBirth;
    
    /**
     * Gender (M/F)
     */
    private String gender;
    
    /**
     * Blood type (e.g., O+, A-, etc.)
     */
    private String bloodType;
    
    /**
     * Place of birth
     */
    private String placeOfBirth;
    
    /**
     * Issue date of the document
     */
    private LocalDate issueDate;
    
    /**
     * Expiration date of the document (if applicable)
     */
    private LocalDate expirationDate;
    
    /**
     * Raw barcode data
     */
    private String rawData;
    
    public enum DocumentType {
        CEDULA,         // Cédula de Ciudadanía (Citizenship Card)
        CEDULA_EXTRANJERIA,  // Cédula de Extranjería (Alien ID)
        DRIVERS_LICENSE      // Licencia de Conducción (Driver's License)
    }
}
