package com.comercialabigail.dto;

import java.math.BigDecimal;

/**
 * DTO de salida para el reporte analítico de Productos de Alta Rotación (RF13).
 */
public class ProductoRotacionDTO {

    private String codigoProducto;
    private String nombreProducto;
    private String categoria;
    private Long unidadesVendidas;
    private BigDecimal totalRecaudado;

    public ProductoRotacionDTO(String codigoProducto, String nombreProducto, String categoria,
                               Long unidadesVendidas, BigDecimal totalRecaudado) {
        this.codigoProducto = codigoProducto;
        this.nombreProducto = nombreProducto;
        this.categoria = categoria;
        this.unidadesVendidas = unidadesVendidas;
        this.totalRecaudado = totalRecaudado;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public String getCategoria() {
        return categoria;
    }

    public Long getUnidadesVendidas() {
        return unidadesVendidas;
    }

    public BigDecimal getTotalRecaudado() {
        return totalRecaudado;
    }
}
