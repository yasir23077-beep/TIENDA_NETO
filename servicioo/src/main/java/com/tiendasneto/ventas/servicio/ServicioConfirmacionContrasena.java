/*
 * Archivo: ServicioConfirmacionContrasena.java
 * Verifica la contrasena de confirmacion contra el hash de la cuenta autenticada.
 * Si falta o no coincide, rechaza la accion con HTTP 403 antes de guardar cambios.
 */
package com.tiendasneto.ventas.servicio;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class ServicioConfirmacionContrasena {
    private final PasswordEncoder passwordEncoder;

    public ServicioConfirmacionContrasena(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public void exigir(String contrasena, UserDetails actor) {
        if (actor == null || !coincide(contrasena, actor.getPassword())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "La contraseña no es correcta. No se realizaron cambios.");
        }
    }

    /** Compara la confirmación recibida por encabezado con un hash BCrypt. */
    public boolean coincide(String valorRecibido, String hashContrasena) {
        if (valorRecibido == null || hashContrasena == null) return false;
        try {
            String contrasena = valorRecibido.startsWith("v1.")
                    ? new String(Base64.getUrlDecoder().decode(valorRecibido.substring(3)), StandardCharsets.UTF_8)
                    : valorRecibido;
            return passwordEncoder.matches(contrasena, hashContrasena);
        } catch (IllegalArgumentException excepcion) {
            return false;
        }
    }
}
