package com.api.idscanner.service;

import com.api.idscanner.dto.BarcodeGenerateRequest;
import com.api.idscanner.dto.BarcodeResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * Servicio para lectura y generación de códigos de barras.
 */
public interface BarcodeService {
    
    /**
     * Lee y decodifica un código de barras desde una imagen.
     *
     * @param file Archivo de imagen con el código de barras
     * @return Contenido extraído del código de barras
     */
    BarcodeResponse readBarcodeFromImage(MultipartFile file);
    
    /**
     * Lee y decodifica un código de barras desde una URL.
     *
     * @param imageUrl URL de la imagen con el código de barras
     * @return Contenido extraído del código de barras
     */
    BarcodeResponse readBarcodeFromUrl(String imageUrl);
    
    /**
     * Lee y decodifica un código de barras desde Base64.
     *
     * @param base64Image Imagen en formato Base64
     * @return Contenido extraído del código de barras
     */
    BarcodeResponse readBarcodeFromBase64(String base64Image);
    
    /**
     * Genera un código de barras con el contenido especificado.
     *
     * @param request Datos para generar el código de barras
     * @return Imagen del código de barras en Base64
     */
    String generateBarcode(BarcodeGenerateRequest request);
}
