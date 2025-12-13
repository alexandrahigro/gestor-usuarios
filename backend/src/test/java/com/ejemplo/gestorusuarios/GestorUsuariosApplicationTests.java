package com.ejemplo.gestorusuarios;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Prueba básica para verificar que el contexto de Spring arranca correctamente
 */
@SpringBootTest
@ActiveProfiles("test")
class GestorUsuariosApplicationTests {

    @Test
    void contextLoads() {
        // Esta prueba verifica que el contexto de Spring se carga sin errores
        // Si esta prueba pasa, significa que:
        // - Todas las dependencias se resuelven correctamente
        // - Los beans se pueden instanciar
        // - La configuración de Spring Boot es válida
    }
}