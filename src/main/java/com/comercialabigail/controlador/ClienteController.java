package com.comercialabigail.controlador;

import com.comercialabigail.dto.ClienteDTO;
import com.comercialabigail.servicio.ClienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC para gestión de clientes frecuentes y mayoristas (CU05, RF09).
 */
@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("criterio", q != null ? q : "");
        model.addAttribute("clientes", clienteService.buscarClientes(q));
        model.addAttribute("nuevoCliente", new ClienteDTO());
        return "clientes/lista";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute ClienteDTO cliente, RedirectAttributes ra) {
        try {
            clienteService.guardarCliente(cliente);
            ra.addFlashAttribute("successMsg", "Cliente guardado correctamente.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/clientes";
    }

    @GetMapping("/{documento}/historial")
    public String verHistorial(@PathVariable String documento, Model model, RedirectAttributes ra) {
        ClienteDTO cliente = clienteService.obtenerPorDocumento(documento);
        if (cliente == null) {
            ra.addFlashAttribute("errorMsg", "Cliente no encontrado.");
            return "redirect:/clientes";
        }
        model.addAttribute("cliente", cliente);
        model.addAttribute("historial", clienteService.obtenerHistorialCompras(documento));
        return "clientes/historial";
    }
}
