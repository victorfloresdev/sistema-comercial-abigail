package com.comercialabigail.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidad del dominio para control de existencias, alertas de stock mínimo (<= 30)
 * y auditoría del usuario que realiza ajustes manuales (RF07, RF08, RF14, RF16).
 */
@Entity
@Table(name = "inventario")
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_inventario")
    private Integer codigoInventario;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codigo_producto", nullable = false, unique = true)
    private Producto producto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "cantidad_actual", nullable = false)
    private Integer cantidadActual;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 30;

    @Column(name = "ubicacion_almacen", nullable = false, length = 60)
    private String ubicacionAlmacen;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "motivo_ultimo_ajuste", length = 150)
    private String motivoUltimoAjuste;

    public Inventario() {
    }

    public boolean requiereReposicion() {
        return cantidadActual != null && stockMinimo != null && cantidadActual <= stockMinimo;
    }

    public Integer getCodigoInventario() {
        return codigoInventario;
    }

    public void setCodigoInventario(Integer codigoInventario) {
        this.codigoInventario = codigoInventario;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Integer getCantidadActual() {
        return cantidadActual;
    }

    public void setCantidadActual(Integer cantidadActual) {
        this.cantidadActual = cantidadActual;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getUbicacionAlmacen() {
        return ubicacionAlmacen;
    }

    public void setUbicacionAlmacen(String ubicacionAlmacen) {
        this.ubicacionAlmacen = ubicacionAlmacen;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public String getMotivoUltimoAjuste() {
        return motivoUltimoAjuste;
    }

    public void setMotivoUltimoAjuste(String motivoUltimoAjuste) {
        this.motivoUltimoAjuste = motivoUltimoAjuste;
    }
}
