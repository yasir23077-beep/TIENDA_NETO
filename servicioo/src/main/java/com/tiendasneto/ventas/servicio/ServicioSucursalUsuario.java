package com.tiendasneto.ventas.servicio;

import com.tiendasneto.ventas.modelo.Sucursal;
import com.tiendasneto.ventas.modelo.UsuarioSistema;
import com.tiendasneto.ventas.repositorio.RepositorioSucursal;
import com.tiendasneto.ventas.repositorio.RepositorioUsuarioSistema;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServicioSucursalUsuario {
    private final RepositorioUsuarioSistema usuarios;
    private final RepositorioSucursal sucursales;

    public ServicioSucursalUsuario(RepositorioUsuarioSistema usuarios, RepositorioSucursal sucursales) {
        this.usuarios = usuarios;
        this.sucursales = sucursales;
    }

    public Sucursal exigirAsignada(UserDetails actor) {
        UsuarioSistema usuario = usuarios.findByUsernameIgnoreCase(actor.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No se encontró la cuenta."));
        Sucursal sucursal = usuario.getSucursal();
        if (sucursal == null || !sucursal.isActiva()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Tu cuenta no tiene una sucursal activa asignada. Solicita al encargado que la configure.");
        }
        return sucursal;
    }

    public Sucursal exigirAsignacion(Long sucursalId, UserDetails actor) {
        Sucursal asignada = exigirAsignada(actor);
        if (!asignada.getId().equals(sucursalId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "La operación solo está permitida en la sucursal asignada a tu cuenta.");
        }
        return asignada;
    }

    public Sucursal buscarActiva(Long sucursalId) {
        return sucursales.findById(sucursalId).filter(Sucursal::isActiva)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una sucursal activa."));
    }
}
