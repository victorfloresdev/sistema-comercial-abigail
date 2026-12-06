package com.comercialabigail.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReporteCierreDTO {

    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private long cantidadVentas;
    private BigDecimal ingresosEfectivo = BigDecimal.ZERO;
    private BigDecimal ingresosYape = BigDecimal.ZERO;
    private BigDecimal totalGeneral = BigDecimal.ZERO;

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public long getCantidadVentas() {
        return cantidadVentas;
    }

    public void setCantidadVentas(long cantidadVentas) {
        this.cantidadVentas = cantidadVentas;
    }

    public BigDecimal getIngresosEfectivo() {
        return ingresosEfectivo;
    }

    public void setIngresosEfectivo(BigDecimal ingresosEfectivo) {
        this.ingresosEfectivo = ingresosEfectivo;
    }

    public BigDecimal getIngresosYape() {
        return ingresosYape;
    }

    public void setIngresosYape(BigDecimal ingresosYape) {
        this.ingresosYape = ingresosYape;
    }

    public BigDecimal getTotalGeneral() {
        return totalGeneral;
    }

    public void setTotalGeneral(BigDecimal totalGeneral) {
        this.totalGeneral = totalGeneral;
    }
}
