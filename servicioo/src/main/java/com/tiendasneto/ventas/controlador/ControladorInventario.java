package com.tiendasneto.ventas.controlador;

import com.tiendasneto.ventas.modelo.Existencia;
import com.tiendasneto.ventas.repositorio.RepositorioExistencia;
import com.tiendasneto.ventas.repositorio.RepositorioProducto;
import com.tiendasneto.ventas.repositorio.RepositorioSucursal;
import com.tiendasneto.ventas.servicio.ServicioAuditoria;
import com.tiendasneto.ventas.servicio.ServicioConfirmacionContrasena;
import com.tiendasneto.ventas.servicio.ServicioInventario;
import com.tiendasneto.ventas.servicio.ServicioSucursalUsuario;
import com.tiendasneto.ventas.transferencia.respuesta.RespuestaExistencia;
import com.tiendasneto.ventas.transferencia.solicitud.SolicitudMovimientoInventario;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventario")
public class ControladorInventario {
    private final RepositorioExistencia existencias;
    private final RepositorioProducto productos;
    private final RepositorioSucursal sucursales;
    private final ServicioInventario inventario;
    private final ServicioAuditoria auditoria;
    private final ServicioConfirmacionContrasena confirmacionContrasena;
    private final ServicioSucursalUsuario sucursalUsuario;

    public ControladorInventario(RepositorioExistencia existencias, RepositorioProducto productos,
            RepositorioSucursal sucursales, ServicioInventario inventario, ServicioAuditoria auditoria,
            ServicioConfirmacionContrasena confirmacionContrasena, ServicioSucursalUsuario sucursalUsuario) {
        this.existencias = existencias;
        this.productos = productos;
        this.sucursales = sucursales;
        this.inventario = inventario;
        this.auditoria = auditoria;
        this.confirmacionContrasena = confirmacionContrasena;
        this.sucursalUsuario = sucursalUsuario;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public java.util.List<RespuestaExistencia> listar(@RequestParam Long sucursalId,
            @AuthenticationPrincipal UserDetails actor) {
        sucursalUsuario.exigirAsignacion(sucursalId, actor);
        var sucursal = sucursales.findById(sucursalId).filter(s -> s.isActiva())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "No se encontró la sucursal."));
        Map<Long, Existencia> porProducto = existencias.listarPorSucursal(sucursalId).stream()
                .collect(java.util.stream.Collectors.toMap(e -> e.getProducto().getId(), e -> e));
        return productos.findByActivoTrueOrderByNombreAsc().stream().map(p -> {
            Existencia e = porProducto.get(p.getId());
            return new RespuestaExistencia(p.getId(), p.getCodigo(), p.getNombre(), p.getCategoria(), p.getPrecio(),
                    sucursal.getId(), sucursal.getNombre(), e == null ? 0 : e.getCantidad());
        }).toList();
    }

    @PostMapping("/movimientos")
    @Transactional
    @PreAuthorize("hasAnyRole('LIDER', 'ENCARGADO')")
    public ResponseEntity<RespuestaExistencia> mover(@Valid @RequestBody SolicitudMovimientoInventario request,
            @AuthenticationPrincipal UserDetails actor,
            @RequestHeader(name = "X-Confirm-Password", required = false) String contrasena) {
        confirmacionContrasena.exigir(contrasena, actor);
        sucursalUsuario.exigirAsignacion(request.sucursalId(), actor);
        int nuevoSaldo = inventario.ajustar(request.productoId(), request.sucursalId(), request.tipo().trim().toUpperCase(),
                request.cantidad(), request.motivo(), actor.getUsername());
        auditoria.registrar(actor.getUsername(), rol(actor), request.tipo().trim().toUpperCase(), "Inventario",
                request.productoId(), request.cantidad() + " pza. · existencia " + nuevoSaldo, null);
        var lista = listar(request.sucursalId(), actor);
        return ResponseEntity.ok(lista.stream().filter(e -> e.productoId().equals(request.productoId())).findFirst().orElseThrow());
    }

    private String rol(UserDetails actor) {
        return actor.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "").toLowerCase();
    }
}
