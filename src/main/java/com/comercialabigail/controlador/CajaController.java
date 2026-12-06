package com.comercialabigail.controlador;

import com.comercialabigail.modelo.ComprobantePago;
import com.comercialabigail.modelo.Usuario;
import com.comercialabigail.servicio.AuthService;
import com.comercialabigail.servicio.CajaService;
import com.comercialabigail.servicio.VentaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/**
 * Controlador MVC de Caja, Cobranza y Emisión de Ticket Térmico 80 mm (CU07, RF07, RF10, RF11).
 */
@Controller
@RequestMapping("/caja")
public class CajaController {

    private final VentaService ventaService;
    private final CajaService cajaService;
    private final AuthService authService;

    public CajaController(VentaService ventaService, CajaService cajaService, AuthService authService) {
        this.ventaService = ventaService;
        this.cajaService = cajaService;
        this.authService = authService;
    }

    @GetMapping
    public String bandejaCaja(Model model) {
        model.addAttribute("pedidosPendientes", ventaService.listarPendientesCobro());
        return "caja/cobros";
    }

    @PostMapping("/cobrar")
    public String cobrar(@RequestParam Integer codigoVenta,
                         @RequestParam String metodoPago,
                         @RequestParam(defaultValue = "NOTA_VENTA") String tipoDocumento,
                         @RequestParam(required = false) BigDecimal montoRecibido,
                         Authentication auth,
                         RedirectAttributes ra) {
        try {
            Usuario cajero = authService.obtenerPorUsername(auth.getName());
            ComprobantePago comp = cajaService.registrarCobroYDescontarStock(
                    codigoVenta, metodoPago, tipoDocumento, montoRecibido, cajero.getIdUsuario());
            ra.addFlashAttribute("successMsg", "Cobro registrado y stock descontado. Comprobante: " + comp.getNumeroComprobante());
            return "redirect:/caja/ticket/" + codigoVenta;
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/caja";
        }
    }

    @GetMapping("/ticket/{codigoVenta}")
    public String verTicket80mm(@PathVariable Integer codigoVenta, Model model, RedirectAttributes ra) {
        ComprobantePago comp = cajaService.buscarComprobantePorVenta(codigoVenta);
        if (comp == null) {
            ra.addFlashAttribute("errorMsg", "No existe comprobante emitido para la venta #" + codigoVenta);
            return "redirect:/caja";
        }
        model.addAttribute("comprobante", comp);
        model.addAttribute("venta", comp.getVenta());
        return "caja/ticket80mm";
    }
}
