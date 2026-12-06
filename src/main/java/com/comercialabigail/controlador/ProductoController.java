package com.comercialabigail.controlador;

import com.comercialabigail.dto.ProductoDTO;
import com.comercialabigail.modelo.Usuario;
import com.comercialabigail.servicio.AuthService;
import com.comercialabigail.servicio.ProductoService;
import com.comercialabigail.servicio.ProveedorService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Controlador Web MVC para registro y catalogación de mercadería (CU03, RF02, RF03).
 */
@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;
    private final ProveedorService proveedorService;
    private final AuthService authService;

    @Value("${app.upload.dir:uploads/productos}")
    private String uploadDir;

    public ProductoController(ProductoService productoService, ProveedorService proveedorService, AuthService authService) {
        this.productoService = productoService;
        this.proveedorService = proveedorService;
        this.authService = authService;
    }

    @GetMapping
    public String listarCatalogo(Model model) {
        model.addAttribute("productos", productoService.listarCatalogo());
        model.addAttribute("proveedores", proveedorService.listarActivos());
        model.addAttribute("nuevoProducto", new ProductoDTO());
        return "productos/catalogo";
    }

    @PostMapping("/guardar")
    public String registrarMercaderia(@ModelAttribute ProductoDTO producto,
                                      @RequestParam(defaultValue = "0") int stockInicial,
                                      @RequestParam(defaultValue = "30") int stockMinimo,
                                      @RequestParam(defaultValue = "Almacén General") String ubicacionAlmacen,
                                      @RequestParam(required = false) MultipartFile imagenArchivo,
                                      Authentication auth,
                                      RedirectAttributes ra) {
        try {
            if (imagenArchivo != null && !imagenArchivo.isEmpty()) {
                String rutaPublica = guardarImagenLocal(producto.getCodigoProducto(), imagenArchivo);
                producto.setImagenUrl(rutaPublica);
            }
            Usuario usuario = authService.obtenerPorUsername(auth.getName());
            productoService.registrarMercaderia(producto, stockInicial, stockMinimo, ubicacionAlmacen, usuario.getIdUsuario());
            ra.addFlashAttribute("successMsg", "Mercadería catalogada correctamente: " + producto.getNombre());
        } catch (IllegalArgumentException | IOException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/productos";
    }

    @PostMapping("/actualizar")
    public String actualizarProducto(@ModelAttribute ProductoDTO producto, RedirectAttributes ra) {
        try {
            productoService.actualizarProducto(producto);
            ra.addFlashAttribute("successMsg", "Producto actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/productos";
    }

    private String guardarImagenLocal(String codigoProducto, MultipartFile archivo) throws IOException {
        Path carpeta = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(carpeta);
        String original = archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "img.png";
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')) : ".png";
        String nombreArchivo = codigoProducto.replaceAll("[^a-zA-Z0-9_-]", "_") + "_" + System.currentTimeMillis() + ext;
        Files.copy(archivo.getInputStream(), carpeta.resolve(nombreArchivo), StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/productos/" + nombreArchivo;
    }
}
