package com.tiendasneto.ventas.servicio;

import com.tiendasneto.ventas.modelo.Existencia;
import com.tiendasneto.ventas.modelo.MovimientoInventario;
import com.tiendasneto.ventas.modelo.Producto;
import com.tiendasneto.ventas.modelo.Sucursal;
import com.tiendasneto.ventas.repositorio.RepositorioExistencia;
import com.tiendasneto.ventas.repositorio.RepositorioMovimientoInventario;
import com.tiendasneto.ventas.repositorio.RepositorioProducto;
import com.tiendasneto.ventas.repositorio.RepositorioSucursal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServicioInventario {
    private final RepositorioExistencia existencias;
    private final RepositorioMovimientoInventario movimientos;
    private final RepositorioProducto productos;
    private final RepositorioSucursal sucursales;

    public ServicioInventario(RepositorioExistencia existencias, RepositorioMovimientoInventario movimientos,
            RepositorioProducto productos, RepositorioSucursal sucursales) {
        this.existencias = existencias;
        this.movimientos = movimientos;
        this.productos = productos;
        this.sucursales = sucursales;
    }
//hibernate
//hace que un conjunto de cambios se confirme o revierta como una sola operacion
    @Transactional
    public int ajustar(Long productoId, Long sucursalId, String tipo, int cantidad, String motivo, String usuario) {
        if (!tipo.equals("ENTRADA") && !tipo.equals("SALIDA")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo debe ser ENTRADA o SALIDA.");
        }
        Producto producto = productos.findById(productoId).filter(Producto::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el producto activo."));
        Sucursal sucursal = sucursales.findById(sucursalId).filter(Sucursal::isActiva)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la sucursal activa."));
        Existencia existencia = bloquearOcrear(producto, sucursal);
        int delta = tipo.equals("ENTRADA") ? cantidad : -cantidad;
        return aplicar(existencia, delta, tipo, cantidad, motivo, usuario);
    }

    @Transactional
    public int descontarVenta(Long productoId, Long sucursalId, int cantidad, String usuario, String folio) {
        Producto producto = productos.findById(productoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no disponible."));
        Sucursal sucursal = sucursales.findById(sucursalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sucursal no disponible."));
        Existencia existencia = bloquearOcrear(producto, sucursal);
        return aplicar(existencia, -cantidad, "VENTA", cantidad, "Venta " + folio, usuario);
    }

    @Transactional
    public void reponerVenta(Long productoId, Long sucursalId, int cantidad, String usuario, String referencia) {
        if (productoId == null || sucursalId == null || cantidad <= 0) return;
        Producto producto = productos.findById(productoId).orElse(null);
        Sucursal sucursal = sucursales.findById(sucursalId).orElse(null);
        if (producto == null || sucursal == null) return;
        aplicar(bloquearOcrear(producto, sucursal), cantidad, "REVERSION", cantidad, referencia, usuario);
    }

    @Transactional
    public void devolverVenta(Long productoId, Long sucursalId, int cantidad, String usuario, String referencia) {
        if (productoId == null || sucursalId == null || cantidad <= 0) return;
        Producto producto = productos.findById(productoId).orElse(null);
        Sucursal sucursal = sucursales.findById(sucursalId).orElse(null);
        if (producto == null || sucursal == null) return;
        aplicar(bloquearOcrear(producto, sucursal), cantidad, "DEVOLUCION", cantidad, referencia, usuario);
    }

    @Transactional
    public void cancelarVenta(Long productoId, Long sucursalId, int cantidad, String usuario, String referencia) {
        if (productoId == null || sucursalId == null || cantidad <= 0) return;
        Producto producto = productos.findById(productoId).orElse(null);
        Sucursal sucursal = sucursales.findById(sucursalId).orElse(null);
        if (producto == null || sucursal == null) return;
        aplicar(bloquearOcrear(producto, sucursal), cantidad, "CANCELACION", cantidad, referencia, usuario);
    }

    private Existencia bloquearOcrear(Producto producto, Sucursal sucursal) {
        var existencia = existencias.bloquear(producto.getId(), sucursal.getId());
        if (existencia.isPresent()) return existencia.get();
        existencias.saveAndFlush(new Existencia(producto, sucursal));
        return existencias.bloquear(producto.getId(), sucursal.getId())
                .orElseThrow(() -> new IllegalStateException("No se pudo inicializar la existencia."));
    }

    private int aplicar(Existencia existencia, int delta, String tipo, int cantidad, String motivo, String usuario) {
        int nuevoSaldo = existencia.getCantidad() + delta;
        if (nuevoSaldo < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Existencia insuficiente para " + existencia.getProducto().getNombre() + ". Disponible: " + existencia.getCantidad() + ".");
        }
        existencia.setCantidad(nuevoSaldo);
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProducto(existencia.getProducto());
        movimiento.setSucursal(existencia.getSucursal());
        movimiento.setTipo(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setExistenciaResultante(nuevoSaldo);
        movimiento.setUsuario(usuario);
        String detalle = motivo == null || motivo.isBlank() ? null : motivo.trim();
        movimiento.setMotivo(detalle != null && detalle.length() > 240 ? detalle.substring(0, 240) : detalle);
        movimientos.save(movimiento);
        return nuevoSaldo;
    }
}
