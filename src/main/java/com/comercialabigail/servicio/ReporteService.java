package com.comercialabigail.servicio;

import com.comercialabigail.dto.ProductoRotacionDTO;
import com.comercialabigail.dto.ReporteCierreDTO;
import com.comercialabigail.interfaces.ReporteCajaDAO;
import com.comercialabigail.interfaces.VentaDAO;
import com.comercialabigail.modelo.ReporteCaja;
import com.comercialabigail.modelo.Usuario;
import com.comercialabigail.modelo.Venta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Servicio de Reportes de Cierre de Caja Diario y Productos de Alta Rotación (CU08, RF12, RF13, RNF08).
 */
@Service
public class ReporteService {

    private final VentaDAO ventaDAO;
    private final ReporteCajaDAO reporteCajaDAO;

    @PersistenceContext
    private EntityManager em;

    public ReporteService(VentaDAO ventaDAO, ReporteCajaDAO reporteCajaDAO) {
        this.ventaDAO = ventaDAO;
        this.reporteCajaDAO = reporteCajaDAO;
    }

    @Transactional
    public ReporteCierreDTO generarCierreCaja(LocalDate fechaInicio, LocalDate fechaFin, Integer idUsuario, boolean guardarRegistro) {
        if (fechaInicio == null || fechaFin == null) {
            fechaInicio = LocalDate.now();
            fechaFin = LocalDate.now();
        }
        if (fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser mayor que la fecha de término.");
        }

        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(LocalTime.MAX);
        List<Venta> ventas = ventaDAO.listarPagadasPorRango(inicio, fin);

        BigDecimal efectivo = BigDecimal.ZERO;
        BigDecimal yape = BigDecimal.ZERO;
        for (Venta v : ventas) {
            if ("EFECTIVO".equalsIgnoreCase(v.getMetodoPago())) {
                efectivo = efectivo.add(v.getMontoTotal());
            } else if ("YAPE".equalsIgnoreCase(v.getMetodoPago())) {
                yape = yape.add(v.getMontoTotal());
            }
        }
        BigDecimal total = efectivo.add(yape);

        if (guardarRegistro && idUsuario != null) {
            ReporteCaja rc = new ReporteCaja();
            rc.setUsuario(em.getReference(Usuario.class, idUsuario));
            rc.setFechaReporte(LocalDateTime.now());
            rc.setIngresosEfectivo(efectivo);
            rc.setIngresosYape(yape);
            rc.setTotalGeneral(total);
            reporteCajaDAO.create(rc);
        }

        ReporteCierreDTO dto = new ReporteCierreDTO();
        dto.setFechaInicio(fechaInicio);
        dto.setFechaFin(fechaFin);
        dto.setCantidadVentas(ventas.size());
        dto.setIngresosEfectivo(efectivo);
        dto.setIngresosYape(yape);
        dto.setTotalGeneral(total);
        return dto;
    }

    public List<ProductoRotacionDTO> obtenerProductosAltaRotacion(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            fechaInicio = LocalDate.now().minusDays(30);
            fechaFin = LocalDate.now();
        }
        if (fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("El rango de fechas ingresado es inválido.");
        }
        return ventaDAO.obtenerRankingRotacion(fechaInicio.atStartOfDay(), fechaFin.atTime(LocalTime.MAX));
    }

    public List<ReporteCaja> listarHistorialCierres() {
        return reporteCajaDAO.findAll();
    }
}
