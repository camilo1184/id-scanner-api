package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DocumentType Tests")
class DocumentTypeTest {

    @Test
    @DisplayName("Should have correct CEDULA_CIUDADANIA description")
    void testCedulaCiudadaniaDescription() {
        assertEquals("Cédula de Ciudadanía", DocumentType.CEDULA_CIUDADANIA.getDescription());
    }

    @Test
    @DisplayName("Should have correct TARJETA_IDENTIDAD description")
    void testTarjetaIdentidadDescription() {
        assertEquals("Tarjeta de Identidad", DocumentType.TARJETA_IDENTIDAD.getDescription());
    }

    @Test
    @DisplayName("Should have correct CEDULA_EXTRANJERIA description")
    void testCedulaExtranjeriaDescription() {
        assertEquals("Cédula de Extranjería", DocumentType.CEDULA_EXTRANJERIA.getDescription());
    }

    @Test
    @DisplayName("Should have correct LICENCIA_CONDUCCION description")
    void testLicenciaConduccionDescription() {
        assertEquals("Licencia de Conducción", DocumentType.LICENCIA_CONDUCCION.getDescription());
    }

    @Test
    @DisplayName("Should have correct UNKNOWN description")
    void testUnknownDescription() {
        assertEquals("Documento no identificado", DocumentType.UNKNOWN.getDescription());
    }

    @Test
    @DisplayName("Should have all expected enum values")
    void testAllEnumValues() {
        DocumentType[] values = DocumentType.values();
        
        assertTrue(values.length >= 5);
        assertNotNull(DocumentType.valueOf("CEDULA_CIUDADANIA"));
        assertNotNull(DocumentType.valueOf("TARJETA_IDENTIDAD"));
        assertNotNull(DocumentType.valueOf("CEDULA_EXTRANJERIA"));
        assertNotNull(DocumentType.valueOf("LICENCIA_CONDUCCION"));
        assertNotNull(DocumentType.valueOf("UNKNOWN"));
    }
}
