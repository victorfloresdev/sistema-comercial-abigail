package com.comercialabigail.controlador;

import com.comercialabigail.dto.ProveedorDTO;
import com.comercialabigail.servicio.ProveedorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC para gestión del directorio de proveedores (CU02, RF15).
 */
@Controller
@RequestMapping("/proveedores")
public class ProveedorController {

    private final ProveedorService proveedorService;

    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("proveedores", proveedorService.listarTodos());
        model.addAttribute("nuevoProveedor", new ProveedorDTO());
        return "proveedores/lista";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute ProveedorDTO proveedor, RedirectAttributes ra) {
        try {
            proveedorService.registrar(proveedor);
            ra.addFlashAttribute("successMsg", "Proveedor registrado correctamente.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/proveedores";
    }

    @PostMapping("/actualizar")
    public String actualizar(@ModelAttribute ProveedorDTO proveedor, RedirectAttributes ra) {
        try {
            proveedorService.actualizar(proveedor);
            ra.addFlashAttribute("successMsg", "Proveedor actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/proveedores";
    }
}
