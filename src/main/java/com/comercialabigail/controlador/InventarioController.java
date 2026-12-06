package com.comercialabigail.controlador;

import com.comercialabigail.modelo.Usuario;
import com.comercialabigail.servicio.AuthService;
import com.comercialabigail.servicio.StockService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC para consulta de stock en tiempo real, alertas y ajuste auditado (CU04, RF08, RF14, RF16).
 */
@Controller
@RequestMapping("/inventario")
public class InventarioController {

    private final StockService stockService;
    private final AuthService authService;

    public InventarioController(StockService stockService, AuthService authService) {
        this.stockService = stockService;
        this.authService = authService;
    }

    @GetMapping
    public String verStock(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("criterio", q != null ? q : "");
        model.addAttribute("inventarios", stockService.consultarInventario(q));
        model.addAttribute("alertas", stockService.obtenerAlertasStockBajo());
        return "inventario/stock";
    }

    @PostMapping("/ajustar")
    public String ajustarStock(@RequestParam String codigoProducto,
                               @RequestParam int nuevaCantidad,
                               @RequestParam String motivo,
                               Authentication auth,
                               RedirectAttributes ra) {
        try {
            Usuario usuario = authService.obtenerPorUsername(auth.getName());
            stockService.ajustarStockAuditado(codigoProducto, nuevaCantidad, usuario.getIdUsuario(), motivo);
            ra.addFlashAttribute("successMsg", "Stock actualizado y auditado para " + codigoProducto);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/inventario";
    }
}
