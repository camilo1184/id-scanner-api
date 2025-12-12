package com.api.idscanner.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para la documentación del API.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Barcode Reader API")
                .version("1.0.0")
                .description("API REST para lectura y generación de códigos de barras. " +
                    "Soporta múltiples formatos: EAN-13, EAN-8, UPC-A, UPC-E, Code 39, Code 128, ITF, Codabar, PDF417, y más.")
                .contact(new Contact()
                    .name("API Support")
                    .email("support@api.com"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("https://www.apache.org/licenses/LICENSE-2.0")))
            .servers(List.of(
                new Server().url("http://localhost:8082/api").description("Servidor de desarrollo")
            ));
    }
}
