package com.api.idscanner.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BarcodeType Tests")
class BarcodeTypeTest {

    @Test
    @DisplayName("Should have all expected barcode types")
    void testAllBarcodeTypes() {
        BarcodeType[] types = BarcodeType.values();
        
        assertTrue(types.length >= 12, "Should have at least 12 barcode types");
        
        // Verify specific types exist
        assertNotNull(BarcodeType.valueOf("CODE_128"));
        assertNotNull(BarcodeType.valueOf("CODE_39"));
        assertNotNull(BarcodeType.valueOf("CODE_93"));
        assertNotNull(BarcodeType.valueOf("DATA_MATRIX"));
        assertNotNull(BarcodeType.valueOf("DATA_MATRIX"));
        assertNotNull(BarcodeType.valueOf("EAN_13"));
        assertNotNull(BarcodeType.valueOf("EAN_8"));
        assertNotNull(BarcodeType.valueOf("UPC_A"));
        assertNotNull(BarcodeType.valueOf("UPC_E"));
        assertNotNull(BarcodeType.valueOf("PDF_417"));
        assertNotNull(BarcodeType.valueOf("AZTEC"));
    }

    @Test
    @DisplayName("Should convert to string correctly")
    void testToString() {
        assertEquals("CODE_128", BarcodeType.CODE_128.toString());
        assertEquals("DATA_MATRIX", BarcodeType.DATA_MATRIX.toString());
        assertEquals("EAN_13", BarcodeType.EAN_13.toString());
    }

    @Test
    @DisplayName("Should parse from string")
    void testValueOf() {
        assertEquals(BarcodeType.CODE_128, BarcodeType.valueOf("CODE_128"));
        assertEquals(BarcodeType.DATA_MATRIX, BarcodeType.valueOf("DATA_MATRIX"));
        assertEquals(BarcodeType.DATA_MATRIX, BarcodeType.valueOf("DATA_MATRIX"));
    }

    @Test
    @DisplayName("Should throw exception for invalid barcode type")
    void testInvalidBarcodeType() {
        assertThrows(IllegalArgumentException.class, 
            () -> BarcodeType.valueOf("INVALID_TYPE"));
    }

    @Test
    @DisplayName("Should support equality comparison")
    void testEquality() {
        BarcodeType type1 = BarcodeType.CODE_128;
        BarcodeType type2 = BarcodeType.CODE_128;
        BarcodeType type3 = BarcodeType.PDF_417;
        
        assertEquals(type1, type2);
        assertNotEquals(type1, type3);
    }

    @Test
    @DisplayName("Should support name() method")
    void testName() {
        assertEquals("CODE_128", BarcodeType.CODE_128.name());
        assertEquals("PDF_417", BarcodeType.PDF_417.name());
        assertEquals("AZTEC", BarcodeType.AZTEC.name());
    }

    @Test
    @DisplayName("Should support ordinal values")
    void testOrdinal() {
        int ordinal1 = BarcodeType.CODE_128.ordinal();
        int ordinal2 = BarcodeType.AZTEC.ordinal();
        
        assertNotEquals(ordinal1, ordinal2);
        assertTrue(ordinal1 >= 0);
        assertTrue(ordinal2 >= 0);
    }
}
