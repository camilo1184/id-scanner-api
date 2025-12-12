package com.api.idscanner.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request to generate a barcode.
 */
@Data
public class BarcodeGenerateRequest {
    
    @NotBlank(message = "Content cannot be empty")
    private String content;
    
    private BarcodeType barcodeType = BarcodeType.CODE_128;
    
    @Min(value = 100, message = "Minimum width is 100px")
    @Max(value = 600, message = "Maximum width is 600px")
    private Integer width = 300;
    
    @Min(value = 50, message = "Minimum height is 50px")
    @Max(value = 300, message = "Maximum height is 300px")
    private Integer height = 100;
    
    @Min(value = 0, message = "Minimum margin is 0")
    @Max(value = 10, message = "Maximum margin is 10")
    private Integer margin = 2;
}
