package com.comercialabigail.dto;

import java.math.BigDecimal;

/**
 * Representa un ítem dentro del carrito dinámico del Punto de Venta (CU06).
 */
public class ItemPedidoDTO {

    private String codigoProducto;
    private String nombreProducto;
    private int cantidad;
    private int stockDisponible;
    private BigDecimal precioMenor;
    private BigDecimal precioMayor;
    private String tipoTarifaAplicada;
    private BigDecimal precioAplicado;
    private BigDecimal subtotal;

    public ItemPedidoDTO() {
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(int stockDisponible) {
        this.stockDisponible = stockDisponible;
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

    public String getTipoTarifaAplicada() {
        return tipoTarifaAplicada;
    }

    public void setTipoTarifaAplicada(String tipoTarifaAplicada) {
        this.tipoTarifaAplicada = tipoTarifaAplicada;
    }

    public BigDecimal getPrecioAplicado() {
        return precioAplicado;
    }

    public void setPrecioAplicado(BigDecimal precioAplicado) {
        this.precioAplicado = precioAplicado;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
