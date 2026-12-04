package com.tiendasneto.ventas.configuracion;

import com.tiendasneto.ventas.repositorio.RepositorioSucursal;
import com.tiendasneto.ventas.repositorio.RepositorioUsuarioSistema;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Asigna la sucursal predeterminada a las cuentas antiguas que aún no tengan asignación. */
@Component
public class AsignarSucursalesIniciales {
    private final RepositorioUsuarioSistema usuarios;
    private final RepositorioSucursal sucursales;

    public AsignarSucursalesIniciales(RepositorioUsuarioSistema usuarios, RepositorioSucursal sucursales) {
        this.usuarios = usuarios;
        this.sucursales = sucursales;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void completarAsignaciones() {
        var predeterminada = sucursales.findFirstByCodigoIgnoreCase("SUC-001").filter(s -> s.isActiva())
                .orElseGet(() -> sucursales.findByActivaTrueOrderByNombreAsc().stream().findFirst()
                        .orElseThrow(() -> new IllegalStateException("No hay sucursales activas para asignar.")));
        asignarDemoSiNoConfigurado("cajero", "SUC-001", predeterminada);
        asignarDemoSiNoConfigurado("lider", "SUC-002", predeterminada);
        asignarDemoSiNoConfigurado("encargado", "SUC-003", predeterminada);
        usuarios.findAll().stream().filter(usuario -> !usuario.isSucursalConfigurada())
                .forEach(usuario -> {
                    if (usuario.getSucursal() == null) usuario.setSucursal(predeterminada);
                    usuario.setSucursalConfigurada(true);
                });
        usuarios.flush();
    }

    private void asignarDemoSiNoConfigurado(String username, String codigoSucursal, com.tiendasneto.ventas.modelo.Sucursal predeterminada) {
        usuarios.findByUsernameIgnoreCase(username).filter(usuario -> !usuario.isSucursalConfigurada()).ifPresent(usuario -> {
            var asignada = sucursales.findFirstByCodigoIgnoreCase(codigoSucursal).filter(s -> s.isActiva()).orElse(predeterminada);
            usuario.setSucursal(asignada);
            usuario.setSucursalConfigurada(true);
        });
    }
}
