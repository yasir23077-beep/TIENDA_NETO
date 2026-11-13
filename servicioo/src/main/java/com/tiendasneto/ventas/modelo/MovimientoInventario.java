package com.tiendasneto.ventas.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_inventario")
public class MovimientoInventario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sucursal_id", nullable = false)
    private Sucursal sucursal;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false)
    private int existenciaResultante;

    @Column(nullable = false, length = 120)
    private String usuario;

    @Column(length = 240)
    private String motivo;

    @Column(nullable = false)
    private LocalDateTime fecha;

    public MovimientoInventario() {}
    @PrePersist void asignarFecha() { if (fecha == null) fecha = LocalDateTime.now(); }
    public void setProducto(Producto v) { producto = v; }
    public void setSucursal(Sucursal v) { sucursal = v; }
    public void setTipo(String v) { tipo = v; }
    public void setCantidad(int v) { cantidad = v; }
    public void setExistenciaResultante(int v) { existenciaResultante = v; }
    public void setUsuario(String v) { usuario = v; }
    public void setMotivo(String v) { motivo = v; }
    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public Sucursal getSucursal() { return sucursal; }
    public String getTipo() { return tipo; }
    public int getCantidad() { return cantidad; }
    public int getExistenciaResultante() { return existenciaResultante; }
    public String getUsuario() { return usuario; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getFecha() { return fecha; }
}
