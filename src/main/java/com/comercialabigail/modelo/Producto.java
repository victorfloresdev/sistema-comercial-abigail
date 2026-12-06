package com.comercialabigail.modelo;

import com.comercialabigail.dto.ProductoDTO;
import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entidad de Dominio (Modelo MVC + Entidad Hibernate) para los productos del catálogo.
 * Conserva la regla de negocio crítica de tarifas por volumen (RF05).
 */
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @Column(name = "codigo_producto", nullable = false, length = 15)
    private String codigoProducto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ruc_proveedor", nullable = false)
    private Proveedor proveedor;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "categoria", nullable = false, length = 50)
    private String categoria;

    @Column(name = "costo_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoBase;

    @Column(name = "precio_menor", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioMenor;

    @Column(name = "precio_mayor", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioMayor;

    @Column(name = "imagen_url", length = 255)
    private String imagenUrl;

    public Producto() {
    }

    public Producto(String codigoProducto, Proveedor proveedor, String nombre, String categoria,
                    BigDecimal costoBase, BigDecimal precioMenor, BigDecimal precioMayor, String imagenUrl) {
        this.codigoProducto = codigoProducto;
        this.proveedor = proveedor;
        this.nombre = nombre;
        this.categoria = categoria;
        this.costoBase = costoBase;
        this.precioMenor = precioMenor;
        this.precioMayor = precioMayor;
        this.imagenUrl = imagenUrl;
    }

    /**
     * Regla de Negocio Crítica (RF05):
     * Minorista (< 12 unidades) frente a Mayorista (>= 12 unidades).
     */
    public double obtenerPrecioPorVolumen(int cantidad) {
        if (cantidad >= 12) {
            return precioMayor != null ? precioMayor.doubleValue() : 0.0;
        }
        return precioMenor != null ? precioMenor.doubleValue() : 0.0;
    }

    public double calcularSubtotal(int cantidad) {
        return obtenerPrecioPorVolumen(cantidad) * cantidad;
    }

    public ProductoDTO toDTO() {
        return new ProductoDTO(
                codigoProducto,
                proveedor != null ? proveedor.getRucProveedor() : null,
                nombre,
                categoria,
                costoBase != null ? costoBase.doubleValue() : 0.0,
                precioMenor != null ? precioMenor.doubleValue() : 0.0,
                precioMayor != null ? precioMayor.doubleValue() : 0.0,
                imagenUrl
        );
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getCostoBase() {
        return costoBase;
    }

    public void setCostoBase(BigDecimal costoBase) {
        this.costoBase = costoBase;
    }

    public BigDecimal getPrecioMenor() {
        return precioMenor;
    }

    public void setPrecioMenor(BigDecimal precioMenor) {
        this.precioMenor = precioMenor;
    }

    public BigDecimal getPrecioMayor() {
        return precioMayor;
    }

    public void setPrecioMayor(BigDecimal precioMayor) {
        this.precioMayor = precioMayor;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
}
