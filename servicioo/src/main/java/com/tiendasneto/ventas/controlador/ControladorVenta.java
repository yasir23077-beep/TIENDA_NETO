package com.tiendasneto.ventas.controlador;

import com.tiendasneto.ventas.modelo.Producto;
import com.tiendasneto.ventas.modelo.Sucursal;
import com.tiendasneto.ventas.modelo.Venta;
import com.tiendasneto.ventas.repositorio.RepositorioProducto;
import com.tiendasneto.ventas.repositorio.RepositorioSucursal;
import com.tiendasneto.ventas.repositorio.RepositorioVenta;
import com.tiendasneto.ventas.servicio.ServicioAuditoria;
import com.tiendasneto.ventas.servicio.ServicioConfirmacionContrasena;
import com.tiendasneto.ventas.servicio.ServicioInventario;
import com.tiendasneto.ventas.servicio.ServicioSucursalUsuario;
import com.tiendasneto.ventas.transferencia.respuesta.RespuestaVenta;
import com.tiendasneto.ventas.transferencia.solicitud.SolicitudVenta;
import com.tiendasneto.ventas.transferencia.solicitud.SolicitudVentaMultiple;
import com.tiendasneto.ventas.transferencia.solicitud.SolicitudDevolucionVenta;
import com.tiendasneto.ventas.transferencia.solicitud.SolicitudCancelacionVenta;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ventas")
public class ControladorVenta {
    private final RepositorioVenta repo;
    private final RepositorioProducto productos;
    private final RepositorioSucursal sucursales;
    private final ServicioAuditoria auditoria;
    private final ServicioInventario inventario;
    private final ServicioConfirmacionContrasena confirmacionContrasena;
    private final ServicioSucursalUsuario sucursalUsuario;

    public ControladorVenta(RepositorioVenta repo, RepositorioProducto productos, RepositorioSucursal sucursales,
            ServicioAuditoria auditoria, ServicioInventario inventario,
            ServicioConfirmacionContrasena confirmacionContrasena,
            ServicioSucursalUsuario sucursalUsuario) {
        this.repo = repo;
        this.productos = productos;
        this.sucursales = sucursales;
        this.auditoria = auditoria;
        this.inventario = inventario;
        this.confirmacionContrasena = confirmacionContrasena;
        this.sucursalUsuario = sucursalUsuario;
    }

    @GetMapping
    public List<RespuestaVenta> listar(@AuthenticationPrincipal UserDetails actor) {
        Sucursal asignada = sucursalUsuario.exigirAsignada(actor);
        return repo.findBySucursalIgnoreCaseOrderByFechaDesc(asignada.getNombre()).stream().map(RespuestaVenta::desde).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaVenta> obtener(@PathVariable Long id, @AuthenticationPrincipal UserDetails actor) {
        Sucursal asignada = sucursalUsuario.exigirAsignada(actor);
        return repo.findById(id).filter(venta -> perteneceASucursal(venta, asignada)).map(RespuestaVenta::desde).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAnyRole('CAJERO', 'LIDER', 'ENCARGADO')")
    public ResponseEntity<RespuestaVenta> crear(@Valid @RequestBody SolicitudVenta request,
            @AuthenticationPrincipal UserDetails actor) {
        Producto producto = productoPorNombre(request.producto());
        Sucursal sucursal = sucursalUsuario.exigirAsignada(actor);
        Venta venta = new Venta();
        venta.setProducto(producto.getNombre());
        venta.setProductoId(producto.getId());
        venta.setCantidad(request.cantidad());
        venta.setSucursal(sucursal.getNombre());
        venta.setFormaPago(request.formaPago() == null ? "EFECTIVO" : request.formaPago());
        venta.setPrecioUnitario(producto.getPrecio());
        venta.setTotal(producto.getPrecio().multiply(BigDecimal.valueOf(request.cantidad())));
        inventario.descontarVenta(producto.getId(), sucursal.getId(), request.cantidad(), actor.getUsername(), "venta directa");
        venta.setInventarioAplicado(true);
        Venta guardada = repo.save(venta);
        auditar(actor, "CREAR", guardada, guardada.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(RespuestaVenta.desde(guardada));
    }

    @PostMapping("/lote")
    @Transactional
    @PreAuthorize("hasAnyRole('CAJERO', 'LIDER', 'ENCARGADO')")
    public ResponseEntity<List<RespuestaVenta>> crearLote(@Valid @RequestBody SolicitudVentaMultiple request,
            @AuthenticationPrincipal UserDetails actor) {
        String folio = "V-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Sucursal sucursal = sucursalUsuario.exigirAsignada(actor);
        LocalDateTime fecha = LocalDateTime.now();
        List<Venta> detalle = new ArrayList<>();

        for (SolicitudVentaMultiple.Detalle item : request.productos()) {
            Producto producto = productos.findById(item.productoId()).filter(Producto::isActivo)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uno de los productos ya no está disponible."));
            inventario.descontarVenta(producto.getId(), sucursal.getId(), item.cantidad(), actor.getUsername(), folio);
            Venta linea = new Venta();
            linea.setFolio(folio);
            linea.setFecha(fecha);
            linea.setProducto(producto.getNombre());
            linea.setProductoId(producto.getId());
            linea.setCantidad(item.cantidad());
            linea.setPrecioUnitario(producto.getPrecio());
            linea.setTotal(producto.getPrecio().multiply(BigDecimal.valueOf(item.cantidad())));
            linea.setSucursal(sucursal.getNombre());
            linea.setFormaPago(request.formaPago());
            linea.setInventarioAplicado(true);
            detalle.add(linea);
        }

        List<Venta> guardadas = repo.saveAll(detalle);
        repo.flush();
        BigDecimal total = guardadas.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        auditoria.registrar(actor.getUsername(), rol(actor), "CREAR", "Venta", guardadas.get(0).getId(),
                folio + " · " + guardadas.size() + " productos · $" + total, sucursal.getNombre());
        return ResponseEntity.status(HttpStatus.CREATED).body(guardadas.stream().map(RespuestaVenta::desde).toList());
    }

    @PostMapping("/{id}/devoluciones")
    @Transactional
    @PreAuthorize("hasAnyRole('LIDER', 'ENCARGADO')")
    public ResponseEntity<RespuestaVenta> devolver(@PathVariable Long id,
            @Valid @RequestBody SolicitudDevolucionVenta request,
            @AuthenticationPrincipal UserDetails actor) {
        Venta venta = repo.bloquearPorId(id).orElse(null);
        if (venta == null) return ResponseEntity.notFound().build();
        exigirMismaSucursal(venta, actor);
        if ("CANCELADA".equals(venta.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La venta ya está cancelada.");
        }
        int pendiente = venta.getCantidad() - venta.getCantidadDevuelta();
        if (request.cantidad() > pendiente) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo quedan " + pendiente + " piezas disponibles para devolver.");
        }
        if (venta.isInventarioAplicado()) {
            Sucursal sucursal = sucursales.findFirstByNombreIgnoreCase(venta.getSucursal())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "No se encontró la sucursal de la venta."));
            inventario.devolverVenta(venta.getProductoId(), sucursal.getId(), request.cantidad(), actor.getUsername(),
                    "Devolución venta #" + id + ": " + request.motivo().trim());
        }
        venta.setCantidadDevuelta(venta.getCantidadDevuelta() + request.cantidad());
        venta.setEstado(venta.getCantidadDevuelta() == venta.getCantidad() ? "DEVUELTA" : "DEVUELTA_PARCIAL");
        venta.setMotivoEstado(request.motivo().trim());
        venta.setFechaEstado(LocalDateTime.now());
        Venta guardada = repo.save(venta);
        auditoria.registrar(actor.getUsername(), rol(actor), "DEVOLUCION", "Venta", id,
                request.cantidad() + " pza. devueltas · " + request.motivo().trim(), venta.getSucursal());
        return ResponseEntity.ok(RespuestaVenta.desde(guardada));
    }

    @PostMapping("/{id}/cancelacion")
    @Transactional
    @PreAuthorize("hasAnyRole('LIDER', 'ENCARGADO')")
    public ResponseEntity<List<RespuestaVenta>> cancelar(@PathVariable Long id,
            @Valid @RequestBody SolicitudCancelacionVenta request,
            @AuthenticationPrincipal UserDetails actor,
            @RequestHeader(name = "X-Confirm-Password", required = false) String contrasena) {
        confirmacionContrasena.exigir(contrasena, actor);
        List<Venta> canceladas = cancelarVenta(id, request.motivo().trim(), actor);
        return ResponseEntity.ok(canceladas.stream().map(RespuestaVenta::desde).toList());
    }

    private List<Venta> cancelarVenta(Long id, String motivo, UserDetails actor) {
        Venta seleccionada = repo.findById(id).orElse(null);
        if (seleccionada == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la venta.");
        List<Venta> lineas = seleccionada.getFolio() == null || seleccionada.getFolio().isBlank()
                ? repo.bloquearPorId(id).map(List::of).orElse(List.of())
                : repo.bloquearPorFolio(seleccionada.getFolio());
        if (lineas.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el ticket.");
        Sucursal asignada = sucursalUsuario.exigirAsignada(actor);
        if (lineas.stream().anyMatch(linea -> !perteneceASucursal(linea, asignada))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el ticket.");
        }
        if (lineas.stream().allMatch(v -> "CANCELADA".equals(v.getEstado()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ticket ya está cancelado.");
        }
        LocalDateTime fecha = LocalDateTime.now();
        for (Venta linea : lineas) {
            if ("CANCELADA".equals(linea.getEstado())) continue;
            int pendiente = linea.getCantidad() - linea.getCantidadDevuelta();
            if (linea.isInventarioAplicado() && pendiente > 0) {
                Sucursal sucursal = sucursales.findFirstByNombreIgnoreCase(linea.getSucursal())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "No se encontró la sucursal de la venta."));
                inventario.cancelarVenta(linea.getProductoId(), sucursal.getId(), pendiente, actor.getUsername(),
                        "Cancelación " + (linea.getFolio() == null ? "venta #" + linea.getId() : "ticket " + linea.getFolio()) + ": " + motivo);
            }
            linea.setCantidadDevuelta(linea.getCantidad());
            linea.setEstado("CANCELADA");
            linea.setMotivoEstado(motivo);
            linea.setFechaEstado(fecha);
        }
        repo.saveAll(lineas);
        auditoria.registrar(actor.getUsername(), rol(actor), "CANCELAR", "Venta", seleccionada.getId(),
                (seleccionada.getFolio() == null ? "Venta #" + seleccionada.getId() : "Ticket " + seleccionada.getFolio()) + " · " + motivo,
                seleccionada.getSucursal());
        return lineas;
    }

    @PutMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('LIDER', 'ENCARGADO')")
    public ResponseEntity<RespuestaVenta> actualizar(@PathVariable Long id, @Valid @RequestBody SolicitudVenta request,
            @AuthenticationPrincipal UserDetails actor,
            @RequestHeader(name = "X-Confirm-Password", required = false) String contrasena) {
        confirmacionContrasena.exigir(contrasena, actor);
        Venta venta = repo.bloquearPorId(id).orElse(null);
        if (venta == null) return ResponseEntity.notFound().build();
        exigirMismaSucursal(venta, actor);
        if (!"ACTIVA".equals(venta.getEstado()) || venta.getCantidadDevuelta() > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Una venta devuelta o cancelada no se puede editar.");
        }
        if (venta.isInventarioAplicado()) {
            Sucursal anterior = sucursales.findFirstByNombreIgnoreCaseAndActivaTrue(venta.getSucursal()).orElse(null);
            if (anterior != null) inventario.reponerVenta(venta.getProductoId(), anterior.getId(), venta.getCantidad(), actor.getUsername(), "Edición de venta #" + id);
        }
        Producto producto = productoPorNombre(request.producto());
        Sucursal sucursal = sucursalUsuario.exigirAsignada(actor);
        inventario.descontarVenta(producto.getId(), sucursal.getId(), request.cantidad(), actor.getUsername(), "edición venta #" + id);
        venta.setProducto(producto.getNombre());
        venta.setProductoId(producto.getId());
        venta.setInventarioAplicado(true);
        venta.setCantidad(request.cantidad());
        venta.setSucursal(sucursal.getNombre());
        if (request.formaPago() != null) venta.setFormaPago(request.formaPago());
        venta.setPrecioUnitario(producto.getPrecio());
        venta.setTotal(producto.getPrecio().multiply(BigDecimal.valueOf(request.cantidad())));
        Venta guardada = repo.save(venta);
        auditar(actor, "ACTUALIZAR", guardada, id);
        return ResponseEntity.ok(RespuestaVenta.desde(guardada));
    }

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('LIDER', 'ENCARGADO')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @AuthenticationPrincipal UserDetails actor,
            @RequestHeader(name = "X-Confirm-Password", required = false) String contrasena) {
        confirmacionContrasena.exigir(contrasena, actor);
        cancelarVenta(id, "Cancelación solicitada desde el historial.", actor);
        return ResponseEntity.noContent().build();
    }

    private Producto productoPorNombre(String nombre) {
        return productos.findFirstByNombreIgnoreCaseAndActivoTrue(nombre.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un producto del catálogo."));
    }

    private Sucursal sucursalPorNombre(String nombre) {
        return sucursales.findFirstByNombreIgnoreCaseAndActivaTrue(nombre.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una sucursal activa."));
    }

    private boolean perteneceASucursal(Venta venta, Sucursal sucursal) {
        return venta.getSucursal() != null && venta.getSucursal().equalsIgnoreCase(sucursal.getNombre());
    }

    private void exigirMismaSucursal(Venta venta, UserDetails actor) {
        if (!perteneceASucursal(venta, sucursalUsuario.exigirAsignada(actor))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la venta.");
        }
    }

    private void auditar(UserDetails actor, String accion, Venta venta, Long id) {
        auditoria.registrar(actor.getUsername(), rol(actor), accion, "Venta", id,
                venta.getProducto() + " · " + venta.getCantidad() + " pza. · $" + venta.getTotal(), venta.getSucursal());
    }

    private String rol(UserDetails actor) {
        return actor.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "").toLowerCase();
    }
}
