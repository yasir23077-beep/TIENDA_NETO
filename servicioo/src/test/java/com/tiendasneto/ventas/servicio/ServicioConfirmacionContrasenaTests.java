package com.tiendasneto.ventas.servicio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class ServicioConfirmacionContrasenaTests {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final ServicioConfirmacionContrasena servicio = new ServicioConfirmacionContrasena(encoder);

    @Test
    void aceptaContrasenaCodificadaConEspaciosYUnicode() {
        String original = " clave Ñ segura ";
        String codificada = "v1." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(original.getBytes(StandardCharsets.UTF_8));
        var actor = User.withUsername("encargado")
                .password(encoder.encode(original))
                .roles("ENCARGADO")
                .build();

        assertDoesNotThrow(() -> servicio.exigir(codificada, actor));
    }

    @Test
    void conservaCompatibilidadConContrasenasAnterioresSinCodificar() {
        String original = "claveAnterior123";
        var actor = User.withUsername("lider")
                .password(encoder.encode(original))
                .roles("LIDER")
                .build();

        assertDoesNotThrow(() -> servicio.exigir(original, actor));
    }

    @Test
    void rechazaContrasenaIncorrectaYContenidoCodificadoInvalido() {
        var actor = User.withUsername("encargado")
                .password(encoder.encode("claveCorrecta123"))
                .roles("ENCARGADO")
                .build();

        assertThrows(ResponseStatusException.class, () -> servicio.exigir("claveIncorrecta123", actor));
        assertFalse(servicio.coincide("v1.%%%", actor.getPassword()));
    }
}
