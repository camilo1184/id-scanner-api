package com.api.idscanner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("IdScannerApiApplication Tests")
class IdScannerApiApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    @DisplayName("Should execute main method without exceptions")
    void shouldExecuteMainMethod() {
        assertDoesNotThrow(() -> IdScannerApiApplication.main(new String[]{}));
    }

    @Test
    @DisplayName("Should load Spring Boot application context")
    void contextLoads() {
        assertNotNull(applicationContext);
    }

    @Test
    @DisplayName("Should have IdScannerApiApplication bean in context")
    void shouldHaveMainApplicationBean() {
        assertNotNull(applicationContext);
        assertTrue(applicationContext.containsBean("idScannerApiApplication"));
    }

    @Test
    @DisplayName("Should initialize all required service beans")
    void shouldInitializeRequiredServices() {
        // Verificar que los servicios principales están cargados
        assertTrue(applicationContext.containsBean("barcodeServiceImpl"));
        assertTrue(applicationContext.containsBean("colombianIdServiceImpl"));
        assertTrue(applicationContext.containsBean("colombianDocumentServiceImpl"));
    }

    @Test
    @DisplayName("Should initialize all controller beans")
    void shouldInitializeControllers() {
        // Verificar que los controladores están cargados
        assertTrue(applicationContext.containsBean("barcodeController"));
        assertTrue(applicationContext.containsBean("colombianIdController"));
        assertTrue(applicationContext.containsBean("colombianDocumentController"));
    }

    @Test
    @DisplayName("Should have OpenAPI configuration bean")
    void shouldHaveOpenApiConfiguration() {
        assertTrue(applicationContext.containsBean("openApiConfig"));
    }

    @Test
    @DisplayName("Application context should be running")
    void applicationContextShouldBeRunning() {
        assertNotNull(applicationContext);
        assertNotNull(applicationContext.getApplicationName());
    }

    @Test
    @DisplayName("Should have all document parsers registered")
    void shouldHaveDocumentParsers() {
        // Verificar que hay parsers registrados
        String[] parserBeans = applicationContext.getBeanNamesForType(
            com.api.idscanner.service.parser.DocumentParser.class
        );
        
        assertNotNull(parserBeans);
        assertTrue(parserBeans.length > 0, "Should have at least one document parser registered");
    }
}
