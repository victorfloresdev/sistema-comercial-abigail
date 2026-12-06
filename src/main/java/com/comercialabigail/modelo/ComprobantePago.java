package com.comercialabigail.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad para comprobantes de venta emitidos en formato térmico de 80 mm (RF11).
 */
@Entity
@Table(name = "comprobante_pago")
public class ComprobantePago {

    @Id
    @Column(name = "numero_comprobante", nullable = false, length = 20)
    private String numeroComprobante;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codigo_venta", nullable = false, unique = true)
    private Venta venta;

    @Column(name = "tipo_documento", nullable = false, length = 20)
    private String tipoDocumento; // BOLETA, NOTA_VENTA

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    @Column(name = "monto_pagado", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoPagado;

    @Column(name = "formato_impresion", nullable = false, length = 20)
    private String formatoImpresion = "80MM";

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "EMITIDO";

    public ComprobantePago() {
    }

    public String getNumeroComprobante() {
        return numeroComprobante;
    }

    public void setNumeroComprobante(String numeroComprobante) {
        this.numeroComprobante = numeroComprobante;
    }

    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public BigDecimal getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(BigDecimal montoPagado) {
        this.montoPagado = montoPagado;
    }

    public String getFormatoImpresion() {
        return formatoImpresion;
    }

    public void setFormatoImpresion(String formatoImpresion) {
        this.formatoImpresion = formatoImpresion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
