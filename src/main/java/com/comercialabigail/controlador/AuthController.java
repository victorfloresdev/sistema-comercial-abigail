package com.comercialabigail.controlador;

import com.comercialabigail.modelo.Usuario;
import com.comercialabigail.servicio.AuthService;
import com.comercialabigail.servicio.StockService;
import com.comercialabigail.servicio.VentaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador de Seguridad, Inicio de Sesión, Menú por Rol y Gestión de Usuarios (CU01, RF01, RNF05).
 */
@Controller
public class AuthController {

    private final AuthService authService;
    private final StockService stockService;
    private final VentaService ventaService;

    public AuthController(AuthService authService, StockService stockService, VentaService ventaService) {
        this.authService = authService;
        this.stockService = stockService;
        this.ventaService = ventaService;
    }

    @GetMapping("/")
    public String raiz() {
        return "redirect:/menu";
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error != null) {
            model.addAttribute("errorMsg", "Credenciales inválidas o usuario inactivo. Intente nuevamente.");
        }
        if (logout != null) {
            model.addAttribute("successMsg", "Sesión cerrada correctamente.");
        }
        return "auth/login";
    }

    @GetMapping("/menu")
    public String menuPrincipal(Authentication auth, Model model) {
        Usuario usuario = authService.obtenerPorUsername(auth.getName());
        model.addAttribute("usuario", usuario);
        model.addAttribute("alertasStock", stockService.obtenerAlertasStockBajo());
        model.addAttribute("pendientesCobro", ventaService.listarPendientesCobro().size());
        return "auth/menu";
    }

    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", authService.listarUsuarios());
        return "auth/usuarios";
    }

    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@RequestParam String nombreCompleto,
                                 @RequestParam String rol,
                                 @RequestParam String username,
                                 @RequestParam String password,
                                 RedirectAttributes ra) {
        try {
            authService.registrarUsuario(nombreCompleto, rol, username, password);
            ra.addFlashAttribute("successMsg", "Usuario registrado correctamente.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/usuarios/estado")
    public String alternarEstado(@RequestParam Integer idUsuario, RedirectAttributes ra) {
        authService.alternarEstado(idUsuario);
        ra.addFlashAttribute("successMsg", "Estado del usuario actualizado.");
        return "redirect:/usuarios";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "auth/acceso_denegado";
    }
}
