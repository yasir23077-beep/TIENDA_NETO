package com.tiendasneto.ventas.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "existencias", uniqueConstraints = @UniqueConstraint(columnNames = {"producto_id", "sucursal_id"}))
public class Existencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sucursal_id", nullable = false)
    private Sucursal sucursal;

    @Column(nullable = false)
    private int cantidad;

    @Version
    private long version;

    public Existencia() {}
    public Existencia(Producto producto, Sucursal sucursal) {
        this.producto = producto;
        this.sucursal = sucursal;
        this.cantidad = 0;
    }
    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public Sucursal getSucursal() { return sucursal; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
