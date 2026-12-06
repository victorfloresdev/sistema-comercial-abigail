package com.comercialabigail.controlador;

import com.comercialabigail.dto.ClienteDTO;
import com.comercialabigail.dto.VentaDTO;
import com.comercialabigail.modelo.Usuario;
import com.comercialabigail.modelo.Venta;
import com.comercialabigail.servicio.AuthService;
import com.comercialabigail.servicio.ClienteService;
import com.comercialabigail.servicio.StockService;
import com.comercialabigail.servicio.VentaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC del Punto de Venta POS dinámico (CU06, RF04, RF05, RF06, RNF04).
 */
@Controller
@RequestMapping("/pos")
public class VentaController {

    private static final String SESSION_CARRITO = "POS_CARRITO";

    private final VentaService ventaService;
    private final StockService stockService;
    private final ClienteService clienteService;
    private final AuthService authService;

    public VentaController(VentaService ventaService, StockService stockService,
                           ClienteService clienteService, AuthService authService) {
        this.ventaService = ventaService;
        this.stockService = stockService;
        this.clienteService = clienteService;
        this.authService = authService;
    }

    @GetMapping
    public String vistaPos(@RequestParam(required = false) String q, HttpSession session, Model model) {
        VentaDTO carrito = obtenerOCrearCarrito(session);
        model.addAttribute("carrito", carrito);
        model.addAttribute("criterio", q != null ? q : "");
        model.addAttribute("inventarios", stockService.consultarInventario(q));
        model.addAttribute("clientes", clienteService.buscarClientes(null));
        return "pos/punto_venta";
    }

    @PostMapping("/cliente")
    public String asociarCliente(@RequestParam(required = false) String documentoCliente, HttpSession session) {
        VentaDTO carrito = obtenerOCrearCarrito(session);
        if (documentoCliente == null || documentoCliente.isBlank()) {
            carrito.setDocumentoCliente(null);
            carrito.setNombreCliente("Cliente General Mostrador");
        } else {
            ClienteDTO cli = clienteService.obtenerPorDocumento(documentoCliente);
            if (cli != null) {
                carrito.setDocumentoCliente(cli.getDocumentoIdentidad());
                carrito.setNombreCliente(cli.getNombresCompletos());
            }
        }
        return "redirect:/pos";
    }

    @PostMapping("/agregar")
    public String agregarItem(@RequestParam String codigoProducto,
                              @RequestParam(defaultValue = "1") int cantidad,
                              HttpSession session,
                              RedirectAttributes ra) {
        VentaDTO carrito = obtenerOCrearCarrito(session);
        try {
            ventaService.agregarOActualizarItem(carrito, codigoProducto, cantidad);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/pos";
    }

    /**
     * Endpoint «Bajar pedido» (RF06) y endpoint JSON rápido para recálculo en < 2s (RNF04).
     */
    @PostMapping("/ajustar")
    public String ajustarCantidad(@RequestParam String codigoProducto,
                                  @RequestParam int nuevaCantidad,
                                  HttpSession session,
                                  RedirectAttributes ra) {
        VentaDTO carrito = obtenerOCrearCarrito(session);
        try {
            ventaService.ajustarCantidadBajarPedido(carrito, codigoProducto, nuevaCantidad);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/pos";
    }

    @PostMapping("/api/ajustar")
    @ResponseBody
    public VentaDTO ajustarCantidadAjax(@RequestParam String codigoProducto,
                                        @RequestParam int nuevaCantidad,
                                        HttpSession session) {
        VentaDTO carrito = obtenerOCrearCarrito(session);
        ventaService.ajustarCantidadBajarPedido(carrito, codigoProducto, nuevaCantidad);
        return carrito;
    }

    @PostMapping("/eliminar")
    public String eliminarItem(@RequestParam String codigoProducto, HttpSession session) {
        VentaDTO carrito = obtenerOCrearCarrito(session);
        ventaService.eliminarItem(carrito, codigoProducto);
        return "redirect:/pos";
    }

    @PostMapping("/confirmar")
    public String confirmarPedido(HttpSession session, Authentication auth, RedirectAttributes ra) {
        VentaDTO carrito = obtenerOCrearCarrito(session);
        try {
            Usuario vendedor = authService.obtenerPorUsername(auth.getName());
            Venta venta = ventaService.confirmarPedidoParaCaja(carrito, vendedor.getIdUsuario());
            session.removeAttribute(SESSION_CARRITO);
            ra.addFlashAttribute("successMsg", "Pedido #" + venta.getCodigoVenta() + " confirmado y enviado a Caja (Total: S/ " + venta.getMontoTotal() + ").");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/pos";
    }

    private VentaDTO obtenerOCrearCarrito(HttpSession session) {
        VentaDTO carrito = (VentaDTO) session.getAttribute(SESSION_CARRITO);
        if (carrito == null) {
            carrito = new VentaDTO();
            carrito.setNombreCliente("Cliente General Mostrador");
            session.setAttribute(SESSION_CARRITO, carrito);
        }
        return carrito;
    }
}
