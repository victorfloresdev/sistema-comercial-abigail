package com.comercialabigail.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad del dominio para el consolidado de cierre diario de caja (RF12).
 */
@Entity
@Table(name = "reporte_caja")
public class ReporteCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_reporte")
    private Integer codigoReporte;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha_reporte", nullable = false)
    private LocalDateTime fechaReporte;

    @Column(name = "ingresos_efectivo", nullable = false, precision = 10, scale = 2)
    private BigDecimal ingresosEfectivo;

    @Column(name = "ingresos_yape", nullable = false, precision = 10, scale = 2)
    private BigDecimal ingresosYape;

    @Column(name = "total_general", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalGeneral;

    public ReporteCaja() {
    }

    public Integer getCodigoReporte() {
        return codigoReporte;
    }

    public void setCodigoReporte(Integer codigoReporte) {
        this.codigoReporte = codigoReporte;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFechaReporte() {
        return fechaReporte;
    }

    public void setFechaReporte(LocalDateTime fechaReporte) {
        this.fechaReporte = fechaReporte;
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
