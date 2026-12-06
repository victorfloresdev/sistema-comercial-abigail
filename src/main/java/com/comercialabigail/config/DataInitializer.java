package com.comercialabigail.config;

import com.comercialabigail.dto.ClienteDTO;
import com.comercialabigail.dto.InventarioDTO;
import com.comercialabigail.dto.ProductoDTO;
import com.comercialabigail.dto.ProveedorDTO;
import com.comercialabigail.interfaces.*;
import com.comercialabigail.modelo.Usuario;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Inicializa usuarios por rol y datos de demostración si la base está vacía,
 * garantizando operación inmediata en PostgreSQL y en el entorno de pruebas.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioDAO usuarioDAO;
    private final ProveedorDAO proveedorDAO;
    private final ProductoDAO productoDAO;
    private final InventarioDAO inventarioDAO;
    private final ClienteDAO clienteDAO;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioDAO usuarioDAO, ProveedorDAO proveedorDAO, ProductoDAO productoDAO,
                           InventarioDAO inventarioDAO, ClienteDAO clienteDAO, PasswordEncoder passwordEncoder) {
        this.usuarioDAO = usuarioDAO;
        this.proveedorDAO = proveedorDAO;
        this.productoDAO = productoDAO;
        this.inventarioDAO = inventarioDAO;
        this.clienteDAO = clienteDAO;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Usuario admin = crearUsuarioSiNoExiste("admin", "Socorro Abigail (Administradora)", "ADMINISTRADOR", "admin123");
        crearUsuarioSiNoExiste("vendedor", "Juan Carlos Vendedor", "VENDEDOR", "vendedor123");
        crearUsuarioSiNoExiste("cajero", "Lucía Cajera", "CAJERO", "cajero123");
        crearUsuarioSiNoExiste("almacen", "Pedro Encargado Almacén", "ALMACEN", "almacen123");

        if (proveedorDAO.read("20601234561") == null) {
            proveedorDAO.create(new ProveedorDTO("20601234561", "Importaciones Juguetes Lima S.A.C.", "987654321", "Lima - Mesa Redonda", true));
        }
        if (proveedorDAO.read("20549876543") == null) {
            proveedorDAO.create(new ProveedorDTO("20549876543", "Distribuidora Navidad Perú E.I.R.L.", "945112233", "Lima - Cercado", true));
        }

        crearProductoEInventarioSiNoExiste("JUG-001", "20601234561", "Muñeca Interactiva Navidad", "Muñecas",
                20.00, 32.00, 25.00, "/img/muneca.jpg", 65, "Pasillo A - Estante 1", admin.getIdUsuario());
        crearProductoEInventarioSiNoExiste("JUG-002", "20601234561", "Carrito Control Remoto 4x4", "Vehículos",
                36.00, 55.00, 45.00, "/img/carrito.jpg", 24, "Pasillo B - Estante 2", admin.getIdUsuario());
        crearProductoEInventarioSiNoExiste("JUG-003", "20549876543", "Set Cocina Infantil Deluxe", "Juegos de Rol",
                40.00, 62.00, 50.00, "/img/cocina.jpg", 42, "Pasillo C - Estante 1", admin.getIdUsuario());

        if (clienteDAO.read("45123456") == null) {
            clienteDAO.create(new ClienteDTO("45123456", "María Elena Huamán Quispe", "MAYORISTA", "968123456", "Huancabamba"));
        }
        if (clienteDAO.read("72987654") == null) {
            clienteDAO.create(new ClienteDTO("72987654", "Carlos Alberto Navarro Pintado", "MAYORISTA", "974556677", "Chulucanas"));
        }
        if (clienteDAO.read("00000000") == null) {
            clienteDAO.create(new ClienteDTO("00000000", "Cliente General Mostrador", "MINORISTA", "000000000", "Piura"));
        }
    }

    private Usuario crearUsuarioSiNoExiste(String username, String nombre, String rol, String rawPass) {
        return usuarioDAO.buscarPorUsername(username).orElseGet(() -> {
            Usuario u = new Usuario(nombre, rol, username, passwordEncoder.encode(rawPass), true);
            usuarioDAO.create(u);
            return u;
        });
    }

    private void crearProductoEInventarioSiNoExiste(String codigo, String rucProv, String nombre, String categoria,
                                                   double costo, double menor, double mayor, String img,
                                                   int stockInicial, String ubicacion, Integer idAdmin) {
        if (productoDAO.read(codigo) == null) {
            productoDAO.create(new ProductoDTO(codigo, rucProv, nombre, categoria, costo, menor, mayor, img));
        }
        if (inventarioDAO.buscarPorCodigoProducto(codigo) == null) {
            InventarioDTO inv = new InventarioDTO();
            inv.setCodigoProducto(codigo);
            inv.setIdUsuario(idAdmin);
            inv.setCantidadActual(stockInicial);
            inv.setStockMinimo(30);
            inv.setUbicacionAlmacen(ubicacion);
            inv.setFechaActualizacion(LocalDateTime.now());
            inv.setMotivoUltimoAjuste("Carga inicial de catálogo");
            inventarioDAO.create(inv);
        }
    }
}
