package com.api.idscanner.dto;

/**
 * Tipos de documentos colombianos soportados.
 */
public enum DocumentType {
    
    CEDULA_CIUDADANIA("CC", "Cédula de Ciudadanía"),
    CEDULA_EXTRANJERIA("CE", "Cédula de Extranjería"),
    TARJETA_IDENTIDAD("TI", "Tarjeta de Identidad"),
    PASAPORTE("PA", "Pasaporte"),
    REGISTRO_CIVIL("RC", "Registro Civil"),
    NIT("NIT", "Número de Identificación Tributaria"),
    LICENCIA_CONDUCCION("LIC", "Licencia de Conducción"),
    TARJETA_PROFESIONAL("TP", "Tarjeta Profesional"),
    CARNET_DIPLOMATICO("CD", "Carnet Diplomático"),
    SALVOCONDUCTO("SC", "Salvoconducto"),
    PERMISO_ESPECIAL("PEP", "Permiso Especial de Permanencia"),
    UNKNOWN("UNK", "Documento no identificado");
    
    private final String code;
    private final String description;
    
    DocumentType(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Obtiene el tipo de documento por código.
     */
    public static DocumentType fromCode(String code) {
        for (DocumentType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
