package com.tiendasneto.ventas.configuracion;

import com.tiendasneto.ventas.modelo.Producto;
import com.tiendasneto.ventas.modelo.Sucursal;
import com.tiendasneto.ventas.modelo.Venta;
import com.tiendasneto.ventas.repositorio.RepositorioProducto;
import com.tiendasneto.ventas.repositorio.RepositorioSucursal;
import com.tiendasneto.ventas.repositorio.RepositorioExistencia;
import com.tiendasneto.ventas.repositorio.RepositorioVenta;
import com.tiendasneto.ventas.servicio.ServicioInventario;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** Carga datos demostrativos faltantes sin modificar los registros existentes. */
@Component
public class CatalogoInicial implements CommandLineRunner {
    private final RepositorioProducto productos;
    private final RepositorioSucursal sucursales;
    private final RepositorioExistencia existencias;
    private final RepositorioVenta ventas;
    private final ServicioInventario inventario;

    public CatalogoInicial(RepositorioProducto productos, RepositorioSucursal sucursales,
            RepositorioExistencia existencias, RepositorioVenta ventas, ServicioInventario inventario) {
        this.productos = productos;
        this.sucursales = sucursales;
        this.existencias = existencias;
        this.ventas = ventas;
        this.inventario = inventario;
    }

    @Override
    public void run(String... args) {
        List<Producto> catalogo = List.of(
                producto("DEMO-001", "Arroz 1 kg", "Abarrotes", "29.90"),
                producto("DEMO-002", "Frijol 1 kg", "Abarrotes", "34.50"),
                producto("DEMO-003", "Leche 1 L", "Lácteos", "27.00"),
                producto("DEMO-004", "Aceite 1 L", "Abarrotes", "42.90"),
                producto("DEMO-005", "Agua 1.5 L", "Bebidas", "15.00"),
                producto("DEMO-006", "Papel higiénico paquete", "Hogar", "39.90"),
                producto("DEMO-007", "Azúcar 1 kg", "Abarrotes", "28.00"),
                producto("DEMO-008", "Harina de trigo 1 kg", "Abarrotes", "22.50"),
                producto("DEMO-009", "Pasta espagueti 200 g", "Abarrotes", "12.00"),
                producto("DEMO-010", "Atún en agua 140 g", "Enlatados", "19.90"),
                producto("DEMO-011", "Huevo 18 piezas", "Lácteos", "54.00"),
                producto("DEMO-012", "Queso panela 400 g", "Lácteos", "62.50"),
                producto("DEMO-013", "Yogur natural 1 kg", "Lácteos", "48.00"),
                producto("DEMO-014", "Jugo de naranja 1 L", "Bebidas", "32.00"),
                producto("DEMO-015", "Refresco 2 L", "Bebidas", "39.00"),
                producto("DEMO-016", "Café soluble 120 g", "Bebidas", "79.90"),
                producto("DEMO-017", "Detergente en polvo 1 kg", "Limpieza", "46.50"),
                producto("DEMO-018", "Jabón de baño", "Higiene", "16.00"),
                producto("DEMO-019", "Papas fritas 150 g", "Botanas", "24.00"),
                producto("DEMO-020", "Galletas de vainilla 150 g", "Botanas", "18.50"),
                producto("DEMO-021", "Croquetas para perro 2 kg", "Mascotas", "112.00"),
                producto("DEMO-022", "Cloro 1 L", "Limpieza", "18.00")
        );
        catalogo.stream().filter(item -> !productos.existsByCodigoIgnoreCase(item.getCodigo())
                        && !productos.existsByNombreIgnoreCase(item.getNombre()))
                .forEach(productos::save);

        List<Sucursal> sedes = List.of(
                sucursal("SUC-001", "Sucursal Centro"),
                sucursal("SUC-002", "Sucursal Norte"),
                sucursal("SUC-003", "Sucursal Sur"),
                sucursal("SUC-004", "Sucursal Oriente"),
                sucursal("SUC-005", "Sucursal Poniente"),
                sucursal("SUC-006", "Sucursal Reforma"),
                sucursal("SUC-007", "Sucursal Mercado"),
                sucursal("SUC-008", "Sucursal Las Flores")
        );
        sedes.stream().filter(item -> !sucursales.existsByCodigoIgnoreCase(item.getCodigo()))
                .forEach(sucursales::save);

        // Crea stock inicial de demostracion solo para pares producto/sucursal sin historial.
        for (Producto producto : productos.findByActivoTrueOrderByNombreAsc()) {
            for (Sucursal sucursal : sucursales.findByActivaTrueOrderByNombreAsc()) {
                if (existencias.findByProductoIdAndSucursalId(producto.getId(), sucursal.getId()).isEmpty()) {
                    inventario.ajustar(producto.getId(), sucursal.getId(), "ENTRADA", 100,
                            "Existencia inicial de demostracion", "sistema-demo");
                }
            }
        }

        // Ventas completamente ficticias para que una instalación nueva muestre el historial.
        // No se repiten al reiniciar y descuentan el stock mediante el servicio normal.
        if (ventas.count() == 0) {
            LocalDateTime ahora = LocalDateTime.now();
            crearTicketDemo("Sucursal Centro", "EFECTIVO", ahora.minusDays(2),
                    new LineaDemo("Arroz 1 kg", 2), new LineaDemo("Leche 1 L", 1));
            crearTicketDemo("Sucursal Norte", "TARJETA", ahora.minusDays(1),
                    new LineaDemo("Aceite 1 L", 1), new LineaDemo("Agua 1.5 L", 2));
            crearTicketDemo("Sucursal Sur", "EFECTIVO", ahora.minusHours(3),
                    new LineaDemo("Frijol 1 kg", 1), new LineaDemo("Papas fritas 150 g", 2));
        }
    }

    private void crearTicketDemo(String nombreSucursal, String formaPago, LocalDateTime fecha, LineaDemo... lineas) {
        Sucursal sucursal = sucursales.findFirstByNombreIgnoreCaseAndActivaTrue(nombreSucursal).orElse(null);
        if (sucursal == null) return;
        String folio = "DEMO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        for (LineaDemo linea : lineas) {
            Producto producto = productos.findFirstByNombreIgnoreCaseAndActivoTrue(linea.producto()).orElse(null);
            if (producto == null) continue;
            inventario.descontarVenta(producto.getId(), sucursal.getId(), linea.cantidad(), "sistema-demo", folio);
            Venta venta = new Venta();
            venta.setFolio(folio);
            venta.setProducto(producto.getNombre());
            venta.setProductoId(producto.getId());
            venta.setCantidad(linea.cantidad());
            venta.setSucursal(sucursal.getNombre());
            venta.setFormaPago(formaPago);
            venta.setPrecioUnitario(producto.getPrecio());
            venta.setTotal(producto.getPrecio().multiply(BigDecimal.valueOf(linea.cantidad())));
            venta.setFecha(fecha);
            venta.setInventarioAplicado(true);
            ventas.save(venta);
        }
    }

    private record LineaDemo(String producto, int cantidad) {}

    private Producto producto(String codigo, String nombre, String categoria, String precio) {
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        producto.setNombre(nombre);
        producto.setCategoria(categoria);
        producto.setPrecio(new BigDecimal(precio));
        producto.setActivo(true);
        return producto;
    }

    private Sucursal sucursal(String codigo, String nombre) {
        Sucursal sucursal = new Sucursal();
        sucursal.setCodigo(codigo);
        sucursal.setNombre(nombre);
        sucursal.setActiva(true);
        return sucursal;
    }
}
