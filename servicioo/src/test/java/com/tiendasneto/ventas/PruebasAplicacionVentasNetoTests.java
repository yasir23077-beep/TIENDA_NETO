// Archivo: src/test/java/com/tiendasneto/ventas/AplicacionVentasNetoTests.java. Funcion: Comprueba que Spring pueda iniciar su contexto.
// Declara el paquete com.tiendasneto.ventas al que pertenece esta clase.
package com.tiendasneto.ventas;

// Importa org.junit.jupiter.api.Test para poder usar ese tipo o paquete en este archivo.
import org.junit.jupiter.api.Test;
// Importa org.springframework.boot.test.context.SpringBootTest para poder usar ese tipo o paquete en este archivo.
import org.springframework.boot.test.context.SpringBootTest;

// Aplica la anotación @SpringBootTest a la declaración que sigue.
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:neto_tests;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"app.security.demo-users.enabled=false"
})
// Declara class AplicacionVentasNetoTests y define su bloque de implementación.
class AplicacionVentasNetoTests {

	// Aplica la anotación @Test a la declaración que sigue.
	@Test
	// Continúa la expresión o declaración iniciada en las líneas cercanas.
	void contextLoads() {
	// Cierra el bloque o la expresión que se definió anteriormente.
	}

// Cierra el bloque o la expresión que se definió anteriormente.
}
