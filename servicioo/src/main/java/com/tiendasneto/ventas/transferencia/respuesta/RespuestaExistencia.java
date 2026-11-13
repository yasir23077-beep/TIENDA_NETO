package com.tiendasneto.ventas.transferencia.respuesta;

import com.tiendasneto.ventas.modelo.Existencia;

public record RespuestaExistencia(Long productoId, String codigo, String nombre, String categoria,
                                  java.math.BigDecimal precio, Long sucursalId, String sucursal,
                                  int existencias) {
    public static RespuestaExistencia desde(Existencia e) {
        var p = e.getProducto();
        return new RespuestaExistencia(p.getId(), p.getCodigo(), p.getNombre(), p.getCategoria(),
                p.getPrecio(), e.getSucursal().getId(), e.getSucursal().getNombre(), e.getCantidad());
    }
}
