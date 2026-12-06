package com.comercialabigail.controlador;

import com.comercialabigail.dto.ProductoRotacionDTO;
import com.comercialabigail.dto.ReporteCierreDTO;
import com.comercialabigail.modelo.Usuario;
import com.comercialabigail.servicio.AuthService;
import com.comercialabigail.servicio.ReporteService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador MVC para Reporte de Cierre de Caja y Productos de Alta Rotación (CU08, RF12, RF13, RNF08).
 */
@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;
    private final AuthService authService;

    public ReporteController(ReporteService reporteService, AuthService authService) {
        this.reporteService = reporteService;
        this.authService = authService;
    }

    @GetMapping
    public String verReportes(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                              Model model) {
        LocalDate fIni = inicio != null ? inicio : LocalDate.now();
        LocalDate fFin = fin != null ? fin : LocalDate.now();
        try {
            ReporteCierreDTO cierre = reporteService.generarCierreCaja(fIni, fFin, null, false);
            List<ProductoRotacionDTO> ranking = reporteService.obtenerProductosAltaRotacion(fIni, fFin);
            model.addAttribute("cierre", cierre);
            model.addAttribute("ranking", ranking);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMsg", e.getMessage());
            model.addAttribute("cierre", new ReporteCierreDTO());
            model.addAttribute("ranking", List.of());
        }
        model.addAttribute("fechaInicio", fIni);
        model.addAttribute("fechaFin", fFin);
        model.addAttribute("historial", reporteService.listarHistorialCierres());
        return "reportes/cierre";
    }

    @PostMapping("/cierre")
    public String registrarCierre(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                                  Authentication auth,
                                  Model model) {
        Usuario admin = authService.obtenerPorUsername(auth.getName());
        try {
            ReporteCierreDTO cierre = reporteService.generarCierreCaja(fechaInicio, fechaFin, admin.getIdUsuario(), true);
            model.addAttribute("cierre", cierre);
            model.addAttribute("ranking", reporteService.obtenerProductosAltaRotacion(fechaInicio, fechaFin));
            model.addAttribute("successMsg", "Cierre de caja guardado correctamente en historial.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMsg", e.getMessage());
            model.addAttribute("cierre", new ReporteCierreDTO());
            model.addAttribute("ranking", List.of());
        }
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("historial", reporteService.listarHistorialCierres());
        return "reportes/cierre";
    }

    @GetMapping("/exportar")
    public void exportarCsv(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                            HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_comercial_abigail.csv");
        ReporteCierreDTO cierre = reporteService.generarCierreCaja(inicio, fin, null, false);
        List<ProductoRotacionDTO> ranking = reporteService.obtenerProductosAltaRotacion(inicio, fin);

        try (PrintWriter pw = response.getWriter()) {
            pw.println("REPORTE CIERRE DE CAJA - COMERCIAL ABIGAIL");
            pw.println("Periodo," + cierre.getFechaInicio() + " a " + cierre.getFechaFin());
            pw.println("Cantidad Ventas," + cierre.getCantidadVentas());
            pw.println("Ingresos Efectivo," + cierre.getIngresosEfectivo());
            pw.println("Ingresos Yape," + cierre.getIngresosYape());
            pw.println("Total General," + cierre.getTotalGeneral());
            pw.println();
            pw.println("RANKING DE ALTA ROTACION");
            pw.println("Codigo,Producto,Categoria,Unidades Vendidas,Total Recaudado");
            for (ProductoRotacionDTO r : ranking) {
                pw.printf("%s,\"%s\",%s,%d,%.2f%n",
                        r.getCodigoProducto(), r.getNombreProducto(), r.getCategoria(),
                        r.getUnidadesVendidas(), r.getTotalRecaudado());
            }
        }
    }
}
