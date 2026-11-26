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

@Service
public class ServicioConfirmacionContrasena {
    private final PasswordEncoder passwordEncoder;

    public ServicioConfirmacionContrasena(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public void exigir(String contrasena, UserDetails actor) {
        if (contrasena == null || actor == null || !passwordEncoder.matches(contrasena, actor.getPassword())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "La contraseña no es correcta. No se realizaron cambios.");
        }
    }
}
