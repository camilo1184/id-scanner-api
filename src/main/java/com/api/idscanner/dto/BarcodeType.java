package com.api.idscanner.dto;

/**
 * Tipos de códigos de barras soportados.
 */
public enum BarcodeType {
    EAN_13,         // Código EAN-13 (productos europeos)
    EAN_8,          // Código EAN-8 (productos pequeños)
    UPC_A,          // Código UPC-A (productos USA/Canadá)
    UPC_E,          // Código UPC-E (productos pequeños USA)
    CODE_39,        // Code 39 (alfanumérico)
    CODE_93,        // Code 93 (alfanumérico compacto)
    CODE_128,       // Code 128 (alfanumérico alta densidad)
    CODABAR,        // Codabar (bibliotecas, bancos de sangre)
    ITF,            // Interleaved 2 of 5 (cajas de envío)
    RSS_14,         // GS1 DataBar
    RSS_EXPANDED,   // GS1 DataBar Expanded
    DATA_MATRIX,    // Data Matrix
    AZTEC,          // Aztec Code
    PDF_417,        // PDF417
    MAXICODE,       // MaxiCode (UPS)
    UNKNOWN         // Tipo desconocido
}
