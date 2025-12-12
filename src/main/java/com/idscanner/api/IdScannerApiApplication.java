package com.idscanner.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for ID Scanner API.
 * High-performance RESTful service for parsing Colombian Identity Documents 
 * and general barcode processing.
 */
@SpringBootApplication
public class IdScannerApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(IdScannerApiApplication.class, args);
    }
}
